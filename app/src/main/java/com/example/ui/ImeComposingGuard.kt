package com.example

import android.content.Context
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.PlatformTextInputSession
import java.util.concurrent.atomic.AtomicInteger

/**
 * Bộ lọc khử bộ đệm composing bị kẹt (stale IME composing buffer) giữa các ô nhập liệu
 * hoặc sau khi xóa ô bằng code (Clear 'X' / reset state) trên giả lập Android (LDPlayer) và bàn phím PC.
 *
 * Thuần Kotlin (không phụ thuộc Android SDK) để có thể kiểm thử đơn vị trực tiếp trên JVM.
 */
class StaleImeComposingFilter {
    @Volatile
    var lastRawComposingFromAnyField: String = ""
        private set

    fun startNewSession(): Session = Session()

    inner class Session {
        private var pendingStalePrefix: String = lastRawComposingFromAnyField
        private var activeStalePrefix: String = ""
        private var hasSeenComposingInSession: Boolean = false
        private var lastEmittedToField: String = ""

        fun onSetComposingRegion(start: Int, end: Int) {
            pendingStalePrefix = ""
            activeStalePrefix = ""
            hasSeenComposingInSession = true
        }

        fun filterSetComposingText(rawText: String, actualFieldText: String): String {
            detectProgrammaticClear(actualFieldText)

            if (rawText.isEmpty()) {
                lastRawComposingFromAnyField = ""
                pendingStalePrefix = ""
                activeStalePrefix = ""
                lastEmittedToField = ""
                return ""
            }

            if (activeStalePrefix.isNotEmpty()) {
                if (rawText.startsWith(activeStalePrefix)) {
                    lastRawComposingFromAnyField = rawText
                    val cleaned = rawText.removePrefix(activeStalePrefix)
                    lastEmittedToField = cleaned
                    hasSeenComposingInSession = true
                    return cleaned
                } else if (activeStalePrefix.startsWith(rawText)) {
                    activeStalePrefix = rawText
                    lastRawComposingFromAnyField = rawText
                    lastEmittedToField = ""
                    return ""
                } else {
                    activeStalePrefix = ""
                    pendingStalePrefix = ""
                    lastRawComposingFromAnyField = rawText
                    lastEmittedToField = rawText
                    hasSeenComposingInSession = true
                    return rawText
                }
            }

            if (pendingStalePrefix.isNotEmpty() && (!hasSeenComposingInSession || actualFieldText.isEmpty())) {
                val delta = rawText.length - pendingStalePrefix.length
                val isStalePrefixLeak =
                    rawText.startsWith(pendingStalePrefix) &&
                        delta in 1..2 &&
                        (actualFieldText.isEmpty() || !actualFieldText.contains(pendingStalePrefix))
                if (isStalePrefixLeak) {
                    activeStalePrefix = pendingStalePrefix
                    pendingStalePrefix = ""
                    lastRawComposingFromAnyField = rawText
                    val cleaned = rawText.removePrefix(activeStalePrefix)
                    lastEmittedToField = cleaned
                    hasSeenComposingInSession = true
                    return cleaned
                }
                pendingStalePrefix = ""
            }

            pendingStalePrefix = ""
            lastRawComposingFromAnyField = rawText
            lastEmittedToField = rawText
            hasSeenComposingInSession = true
            return rawText
        }

        fun filterCommitText(rawText: String, actualFieldText: String): String {
            detectProgrammaticClear(actualFieldText)

            if (activeStalePrefix.isNotEmpty() && rawText.startsWith(activeStalePrefix)) {
                val cleaned = rawText.removePrefix(activeStalePrefix)
                activeStalePrefix = ""
                pendingStalePrefix = ""
                lastRawComposingFromAnyField = ""
                hasSeenComposingInSession = true
                lastEmittedToField = cleaned
                return cleaned
            }

            if (pendingStalePrefix.isNotEmpty() && (!hasSeenComposingInSession || actualFieldText.isEmpty())) {
                val delta = rawText.length - pendingStalePrefix.length
                val isStalePrefixLeak =
                    rawText.startsWith(pendingStalePrefix) &&
                        delta in 1..2 &&
                        (actualFieldText.isEmpty() || !actualFieldText.contains(pendingStalePrefix))
                if (isStalePrefixLeak) {
                    val cleaned = rawText.removePrefix(pendingStalePrefix)
                    activeStalePrefix = ""
                    pendingStalePrefix = ""
                    lastRawComposingFromAnyField = ""
                    hasSeenComposingInSession = true
                    lastEmittedToField = cleaned
                    return cleaned
                }
            }

            pendingStalePrefix = ""
            activeStalePrefix = ""
            lastRawComposingFromAnyField = ""
            hasSeenComposingInSession = true
            lastEmittedToField = actualFieldText + rawText
            return rawText
        }

        fun onFinishComposingText() {
            activeStalePrefix = ""
        }

        fun onDeleteSurroundingText(beforeLength: Int, afterLength: Int) {
            if (activeStalePrefix.isEmpty() && beforeLength > 0 && lastRawComposingFromAnyField.isNotEmpty()) {
                val dropCount = minOf(beforeLength, lastRawComposingFromAnyField.length)
                lastRawComposingFromAnyField = lastRawComposingFromAnyField.dropLast(dropCount)
            }
        }

        private fun detectProgrammaticClear(actualFieldText: String) {
            if (actualFieldText.isEmpty() && lastEmittedToField.isNotEmpty()) {
                pendingStalePrefix = lastRawComposingFromAnyField
                activeStalePrefix = ""
                hasSeenComposingInSession = false
                lastEmittedToField = ""
            }
        }
    }
}

/**
 * InputConnectionWrapper lọc các lệnh setComposingText / commitText có mang theo
 * tiền tố composing cũ từ ô trước hoặc trước khi ô bị xóa bằng code.
 */
class StaleComposingGuardInputConnection(
    target: InputConnection,
    private val session: StaleImeComposingFilter.Session
) : InputConnectionWrapper(target, true) {

    private fun readActualFieldText(): String = runCatching {
        val before = getTextBeforeCursor(2000, 0)?.toString().orEmpty()
        val after = getTextAfterCursor(2000, 0)?.toString().orEmpty()
        before + after
    }.getOrDefault("")

    override fun setComposingRegion(start: Int, end: Int): Boolean {
        session.onSetComposingRegion(start, end)
        return super.setComposingRegion(start, end)
    }

    override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean {
        val raw = text?.toString().orEmpty()
        val cleaned = session.filterSetComposingText(raw, readActualFieldText())
        val adjustedCursor = if (cleaned.length != raw.length && newCursorPosition > 0) 1 else newCursorPosition
        return super.setComposingText(cleaned, adjustedCursor)
    }

    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
        val raw = text?.toString().orEmpty()
        val cleaned = session.filterCommitText(raw, readActualFieldText())
        val adjustedCursor = if (cleaned.length != raw.length && newCursorPosition > 0) 1 else newCursorPosition
        return super.commitText(cleaned, adjustedCursor)
    }

    override fun finishComposingText(): Boolean {
        session.onFinishComposingText()
        return super.finishComposingText()
    }

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
        session.onDeleteSurroundingText(beforeLength, afterLength)
        return super.deleteSurroundingText(beforeLength, afterLength)
    }

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
        session.onDeleteSurroundingText(beforeLength, afterLength)
        return super.deleteSurroundingTextInCodePoints(beforeLength, afterLength)
    }
}

/**
 * Bọc toàn bộ cây Compose UI để mọi OutlinedTextField / BasicTextField trong ứng dụng
 * đều có fieldId riêng biệt và được bảo vệ khỏi lỗi dính/kẹt composing buffer của IME.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ProvideImeComposingGuard(content: @Composable () -> Unit) {
    val tracker = remember { StaleImeComposingFilter() }
    val fieldIdGenerator = remember { AtomicInteger(1000) }

    val interceptor = remember(tracker, fieldIdGenerator) {
        PlatformTextInputInterceptor { request, nextHandler ->
            val sessionFieldId = fieldIdGenerator.incrementAndGet()
            val session = tracker.startNewSession()
            val wrappedRequest = PlatformTextInputMethodRequest { outAttributes ->
                val base = request.createInputConnection(outAttributes)
                outAttributes.fieldId = sessionFieldId
                outAttributes.imeOptions = outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_EXTRACT_UI
                if ((outAttributes.inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT) {
                    val variation = outAttributes.inputType and InputType.TYPE_MASK_VARIATION
                    val isSensitiveOrStructured = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                        variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                        variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                        variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                        variation == InputType.TYPE_TEXT_VARIATION_URI
                    if (isSensitiveOrStructured) {
                        outAttributes.inputType = outAttributes.inputType or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                    }
                }
                StaleComposingGuardInputConnection(base, session)
            }
            nextHandler.startInputMethod(wrappedRequest)
        }
    }

    InterceptPlatformTextInput(interceptor = interceptor, content = content)
}

/**
 * Ép InputMethodManager khởi động lại phiên nhập liệu (xóa sạch composing buffer của IME)
 * khi người dùng bấm nút Xóa nhanh ('X').
 */
fun resetImeInput(view: View) {
    runCatching {
        val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.restartInput(view)
    }
}
