const http = require('http');
const fs = require('fs');
const path = require('path');
const { spawn } = require('child_process');
const assert = require('assert');

const PORT = 3099;
const SANDBOX_TENANTS_FILE = path.join(__dirname, 'test_tenants_sandbox.json');
const SANDBOX_CONFIG_FILE = path.join(__dirname, 'test_portal_config_sandbox.json');
const SANDBOX_AI_CONFIG_FILE = path.join(__dirname, 'test_ai_config_sandbox.json');
const SANDBOX_BACKUP_DIR = path.join(__dirname, 'test_backups_sandbox');
const DEV_PIN = '247208';

function request(method, reqPath, body = null, headers = {}) {
  return new Promise((resolve, reject) => {
    const bodyStr = body !== null ? (typeof body === 'string' ? body : JSON.stringify(body)) : null;
    const reqHeaders = Object.assign({}, headers);
    if (bodyStr !== null) {
      if (!reqHeaders['Content-Type']) reqHeaders['Content-Type'] = 'application/json';
      reqHeaders['Content-Length'] = Buffer.byteLength(bodyStr);
    }
    const req = http.request({
      hostname: '127.0.0.1',
      port: PORT,
      path: reqPath,
      method,
      headers: reqHeaders
    }, (res) => {
      const chunks = [];
      res.on('data', c => chunks.push(c));
      res.on('end', () => {
        const text = Buffer.concat(chunks).toString('utf8');
        let json = null;
        try { json = text ? JSON.parse(text) : null; } catch (_) {}
        resolve({ status: res.statusCode, text, json, headers: res.headers });
      });
    });
    req.on('error', reject);
    if (bodyStr !== null) req.write(bodyStr);
    req.end();
  });
}

function startServer(envExtra = {}) {
  return new Promise((resolve, reject) => {
    const child = spawn(process.execPath, [path.join(__dirname, 'server.js')], {
      env: Object.assign({}, process.env, {
        PORT: String(PORT),
        TENANTS_FILE: SANDBOX_TENANTS_FILE,
        PORTAL_CONFIG_FILE: SANDBOX_CONFIG_FILE,
        AI_CONFIG_FILE: SANDBOX_AI_CONFIG_FILE,
        BACKUP_DIR: SANDBOX_BACKUP_DIR,
        DEV_ADMIN_PIN: DEV_PIN,
        GEMINI_API_KEY: '',
        FIREBASE_SERVICE_ACCOUNT_JSON: '',
        GITHUB_TOKEN: ''
      }, envExtra),
      stdio: ['ignore', 'pipe', 'pipe']
    });
    let started = false;
    child.stdout.on('data', (d) => {
      if (!started && d.toString().includes('Web Portal:')) {
        started = true;
        resolve(child);
      }
    });
    child.stderr.on('data', (d) => {
      const msg = d.toString();
      if (!msg.includes('DeprecationWarning')) {
        process.stderr.write(`Server stderr: ${msg}`);
      }
    });
    child.on('exit', (code) => {
      if (!started) reject(new Error(`Server exited early with code ${code}`));
    });
    setTimeout(() => {
      if (!started) {
        child.kill();
        reject(new Error('Server start timeout'));
      }
    }, 8000);
  });
}

function cleanup() {
  [SANDBOX_TENANTS_FILE, SANDBOX_CONFIG_FILE, SANDBOX_AI_CONFIG_FILE].forEach(f => {
    try { if (fs.existsSync(f)) fs.unlinkSync(f); } catch (_) {}
  });
  try {
    fs.rmSync(SANDBOX_BACKUP_DIR, { recursive: true, force: true });
  } catch (_) {}
}

async function runTests() {
  console.log('=== Bắt đầu kiểm thử toàn diện Backend .id.vn / Render / License / Bảo mật ===');
  cleanup();

  const futureMs = Date.now() + 30 * 86400000;
  const pastMs = Date.now() - 2 * 86400000;
  const initialTenants = [
    {
      id: 'spa_active',
      name: 'Spa Hoa Sen',
      ownerPhone: '0911222333',
      plan: 'Gói 1 Tháng',
      expiredAt: futureMs,
      isActive: true,
      monthlyFee: 500000,
      tempPin: '654321'
    },
    {
      id: 'spa_expired',
      name: 'Spa Hết Hạn',
      ownerPhone: '0922333444',
      plan: 'Gói 1 Tháng',
      expiredAt: pastMs,
      isActive: true,
      monthlyFee: 500000,
      tempPin: '111222'
    }
  ];
  fs.writeFileSync(SANDBOX_TENANTS_FILE, JSON.stringify(initialTenants, null, 2), 'utf8');

  let proc = await startServer();
  try {
    // 1. Health endpoints for UptimeRobot & fresh default appUpdate version (4.1.0)
    const h1 = await request('GET', '/health');
    const h2 = await request('GET', '/api/health');
    assert.strictEqual(h1.status, 200);
    assert.strictEqual(h1.json.status, 'OK');
    assert.strictEqual(h2.status, 200);
    const freshAppUpdate = await request('GET', '/api/app-update');
    assert.strictEqual(freshAppUpdate.status, 200);
    assert.strictEqual(freshAppUpdate.json.appUpdate.version, '4.1.0', 'Fresh server default appUpdate.version must be 4.1.0');
    const freshPortalCfg = await request('GET', '/api/system/portal-config');
    assert.strictEqual(freshPortalCfg.status, 200);
    assert.strictEqual(freshPortalCfg.json.appUpdate.version, '4.1.0', 'Fresh portal-config appUpdate.version must be 4.1.0');
    console.log('✓ Test 1: /health & /api/health trả 200 OK; mặc định appUpdate.version === "4.1.0"');

    // 2. Unauthenticated GET /api/tenants strips tempPin; write APIs return 401
    const pubList = await request('GET', '/api/tenants');
    assert.strictEqual(pubList.status, 200);
    assert.strictEqual(pubList.json.length, 2);
    assert.strictEqual(pubList.json[0].tempPin, undefined, 'Public GET must not leak tempPin!');
    const unauthPost = await request('POST', '/api/tenants', []);
    assert.strictEqual(unauthPost.status, 401);
    const unauthDel = await request('DELETE', '/api/tenants?id=spa_active');
    assert.strictEqual(unauthDel.status, 401);
    const unauthCfg = await request('POST', '/api/system/portal-config', { globalMaintenance: true });
    assert.strictEqual(unauthCfg.status, 401);
    console.log('✓ Test 2: Chặn toàn bộ API ghi khi chưa xác thực (401) & ẩn tempPin với khách công khai');

    // 3. Dev Login (wrong PIN 401, right PIN 200 + Bearer token, rememberMe 30d + /api/dev/session)
    const badLogin = await request('POST', '/api/dev/login', { pin: '000000' });
    assert.strictEqual(badLogin.status, 401);
    const unauthSession = await request('GET', '/api/dev/session');
    assert.strictEqual(unauthSession.status, 401);
    const goodLogin = await request('POST', '/api/dev/login', { pin: DEV_PIN, rememberMe: true });
    assert.strictEqual(goodLogin.status, 200);
    assert.strictEqual(goodLogin.json.success, true);
    assert.strictEqual(goodLogin.json.rememberMe, true);
    assert.strictEqual(goodLogin.json.expiresInSeconds, 30 * 86400);
    const authHeader = { Authorization: `Bearer ${goodLogin.json.token}` };
    const goodSession = await request('GET', '/api/dev/session', null, authHeader);
    assert.strictEqual(goodSession.status, 200);
    assert.strictEqual(goodSession.json.authenticated, true);
    const devList = await request('GET', '/api/tenants', null, authHeader);
    assert.strictEqual(devList.json[0].tempPin, '654321', 'Dev GET should include tempPin');
    console.log('✓ Test 3: POST /api/dev/login cấp HMAC Bearer Token chuẩn (hỗ trợ Ghi nhớ 30 ngày & /api/dev/session)');

    // 4. License check & auto-lock on expiredAt + extend +30 days unlocks immediately
    const activeCheck = await request('GET', '/api/check-license?phone=0911222333');
    assert.strictEqual(activeCheck.json.success, true);
    assert.strictEqual(activeCheck.json.active, true);
    const expiredCheck = await request('GET', '/api/check-license?phone=0922333444');
    assert.strictEqual(expiredCheck.json.success, false);
    assert.strictEqual(expiredCheck.json.locked, true);
    assert.strictEqual(expiredCheck.json.expired, true);

    const extRes = await request('POST', '/api/tenants/extend', { id: 'spa_expired', days: 30, planName: 'Gói 1 Tháng' }, authHeader);
    assert.strictEqual(extRes.status, 200);
    assert.strictEqual(extRes.json.success, true);
    assert.ok(extRes.json.tenant.daysLeft >= 29);

    const unlockedCheck = await request('GET', '/api/check-license?phone=0922333444');
    assert.strictEqual(unlockedCheck.json.success, true);
    assert.strictEqual(unlockedCheck.json.active, true);
    console.log('✓ Test 4: Tự khóa khi hết hạn expiredAt & gia hạn +30 ngày mở khóa ngay lập tức');

    // 5. Auth rejects universal PIN bypass (247208 / 1234 / empty) & accepts exact tempPin
    const bypass1 = await request('GET', '/api/tenants/auth?phone=0911222333&pin=247208');
    assert.strictEqual(bypass1.json.success, false);
    const bypass2 = await request('GET', '/api/tenants/auth?phone=0911222333&pin=1234');
    assert.strictEqual(bypass2.json.success, false);
    const bypass3 = await request('GET', '/api/tenants/auth?phone=0911222333');
    assert.strictEqual(bypass3.json.success, false);
    const validAuth = await request('POST', '/api/tenants/auth', { phone: '0911222333', pin: '654321' });
    assert.strictEqual(validAuth.json.success, true);

    // 5b. Self-service Spa Owner PIN change (/api/tenants/change-pin)
    const badChange = await request('POST', '/api/tenants/change-pin', { phone: '0911222333', oldPin: '000000', newPin: '998877' });
    assert.strictEqual(badChange.status, 401);
    const goodChange = await request('POST', '/api/tenants/change-pin', { phone: '0911222333', oldPin: '654321', newPin: '998877' });
    assert.strictEqual(goodChange.status, 200);
    assert.strictEqual(goodChange.json.success, true);
    const oldPinFail = await request('POST', '/api/tenants/auth', { phone: '0911222333', pin: '654321' });
    assert.strictEqual(oldPinFail.json.success, false);
    const newPinOk = await request('POST', '/api/tenants/auth', { phone: '0911222333', pin: '998877' });
    assert.strictEqual(newPinOk.json.success, true);
    console.log('✓ Test 5: Chặn PIN cửa hậu (247208/1234/rỗng) & Chủ Spa tự đổi PIN an toàn qua /api/tenants/change-pin');

    // 6. Server-side Pricing, Bank Config & App Update Broadcast persistence
    const saveCfg = await request('POST', '/api/system/portal-config', {
      pricingPlans: [{ id: '1_month', name: 'Dùng Thử 1 Tháng', days: 30, fee: 0, enabled: true, tag: 'Free' }],
      bankConfig: { bankCode: 'VCB', bankName: 'Vietcombank', accountNo: '99998888', accountName: 'TEST OWNER' },
      customDomain: 'spa.id.vn',
      appUpdate: {
        enabled: true,
        version: '4.0.2',
        title: 'Bản cập nhật v4.0.2',
        message: 'Lên web tải bản mới nhất!',
        downloadUrl: 'https://hoangdev08.id.vn/KhiemThiViet-CaiDat.apk',
        forceUpdate: false
      }
    }, authHeader);
    assert.strictEqual(saveCfg.status, 200);
    const getCfg = await request('GET', '/api/system/portal-config');
    assert.strictEqual(getCfg.json.pricingPlans[0].name, 'Dùng Thử 1 Tháng');
    assert.strictEqual(getCfg.json.bankConfig.bankCode, 'VCB');
    assert.strictEqual(getCfg.json.customDomain, 'spa.id.vn');
    const getAppUpdate = await request('GET', '/api/app-update');
    assert.strictEqual(getAppUpdate.status, 200);
    assert.strictEqual(getAppUpdate.json.appUpdate.enabled, true);
    assert.strictEqual(getAppUpdate.json.appUpdate.version, '4.0.2');
    console.log('✓ Test 6: Lưu & đồng bộ Bảng giá, Ngân hàng, tên miền .id.vn và Thông báo cập nhật App (/api/app-update)');

    // 6b. Cloud Backup Per-Tenant & Dev Snapshot API (Layer 1 + Layer 2)
    const sampleBackupStr = JSON.stringify({ khs: [{ id: 'kh_t1', ten: 'Khách Test', sdt: '0909' }], luots: [] });
    const badBackupUp = await request('POST', '/api/tenants/backup', {
      tenantId: 'spa_active',
      phone: '0911222333',
      pin: '000000',
      backupJson: sampleBackupStr
    });
    assert.strictEqual(badBackupUp.status, 401);
    const goodBackupUp = await request('POST', '/api/tenants/backup', {
      tenantId: 'spa_active',
      phone: '0911222333',
      pin: '998877',
      summary: { khs: 1, luots: 0 },
      backupJson: sampleBackupStr
    });
    assert.strictEqual(goodBackupUp.status, 200);
    assert.strictEqual(goodBackupUp.json.success, true);

    const badBackupDl = await request('POST', '/api/tenants/backup/download', {
      tenantId: 'spa_active',
      phone: '0911222333',
      pin: '000000'
    });
    assert.strictEqual(badBackupDl.status, 401);
    const goodBackupDl = await request('POST', '/api/tenants/backup/download', {
      tenantId: 'spa_active',
      phone: '0911222333',
      pin: '998877'
    });
    assert.strictEqual(goodBackupDl.status, 200);
    assert.strictEqual(goodBackupDl.json.backupJson, sampleBackupStr);

    const unauthDevBackup = await request('GET', '/api/tenants/backup?tenantId=spa_active');
    assert.strictEqual(unauthDevBackup.status, 401);
    const authDevBackup = await request('GET', '/api/tenants/backup?tenantId=spa_active', null, authHeader);
    assert.strictEqual(authDevBackup.status, 200);
    assert.strictEqual(authDevBackup.json.backupJson, sampleBackupStr);

    const unauthSnap = await request('GET', '/api/dev/snapshot');
    assert.strictEqual(unauthSnap.status, 401);
    const authSnap = await request('GET', '/api/dev/snapshot', null, authHeader);
    assert.strictEqual(authSnap.status, 200);
    assert.strictEqual(authSnap.json.appUpdate.version, '4.0.2');
    console.log('✓ Test 6b: Cloud Backup từng cơ sở (gzip + xác thực PIN/Dev) & Dev Snapshot (/api/dev/snapshot)');

    // 6c. System AI Config persistence, format validation, anonymous redaction & /api/system/ai-config/sync
    const unauthAiSave = await request('POST', '/api/system/ai-config', { apiKey: 'AIzaSyTestBackendPersistence_123456789' });
    assert.strictEqual(unauthAiSave.status, 401);

    for (const badKey of ['bad-key', 'ya29.oauth_token_not_allowed', 'YOUR_GEMINI_API_KEY', 'AIzaSy123456789012345 6789']) {
      const badAiSave = await request('POST', '/api/system/ai-config', { apiKey: badKey, model: 'gemini-2.5-flash' }, authHeader);
      assert.strictEqual(badAiSave.status, 400, `Invalid key "${badKey}" must be rejected with 400`);
      assert.strictEqual(badAiSave.json.success, false);
    }

    const testAiKey = 'AIzaSyTestBackendPersistence_123456789';
    const goodAiSave = await request('POST', '/api/system/ai-config', {
      apiKey: testAiKey,
      model: 'gemini-2.5-flash',
      lastStatus: 'valid',
      lastError: ''
    }, authHeader);
    assert.strictEqual(goodAiSave.status, 200);
    assert.strictEqual(goodAiSave.json.success, true);
    assert.strictEqual(goodAiSave.json.configured, true);
    assert.strictEqual(goodAiSave.json.hasKey, true);

    const anonAiGet = await request('GET', '/api/system/ai-config');
    assert.strictEqual(anonAiGet.status, 200);
    assert.strictEqual(anonAiGet.json.configured, true);
    assert.strictEqual(anonAiGet.json.hasKey, true);
    assert.strictEqual(anonAiGet.json.apiKey, '', 'Anonymous GET /api/system/ai-config must strip apiKey');

    const devAiGet = await request('GET', '/api/system/ai-config', null, authHeader);
    assert.strictEqual(devAiGet.status, 200);
    assert.strictEqual(devAiGet.json.apiKey, testAiKey);
    assert.strictEqual(devAiGet.json.model, 'gemini-2.5-flash');
    assert.strictEqual(devAiGet.json.lastStatus, 'valid');

    const badAiSync = await request('POST', '/api/system/ai-config/sync', {
      tenantId: 'spa_active',
      phone: '0911222333',
      pin: '000000'
    });
    assert.strictEqual(badAiSync.status, 401);

    const tenantAiSync = await request('POST', '/api/system/ai-config/sync', {
      tenantId: 'spa_active',
      phone: '0911222333',
      pin: '998877'
    });
    assert.strictEqual(tenantAiSync.status, 200);
    assert.strictEqual(tenantAiSync.json.success, true);
    assert.strictEqual(tenantAiSync.json.configured, true);
    assert.strictEqual(tenantAiSync.json.hasKey, true);
    assert.strictEqual(tenantAiSync.json.apiKey, testAiKey);
    assert.strictEqual(tenantAiSync.json.model, 'gemini-2.5-flash');

    const rootAdminAiSync = await request('POST', '/api/system/ai-config/sync', {
      phone: '0397772963',
      pin: DEV_PIN
    });
    assert.strictEqual(rootAdminAiSync.status, 200);
    assert.strictEqual(rootAdminAiSync.json.apiKey, testAiKey);

    // Locked/inactive tenant must receive 403 on /api/system/ai-config/sync
    const currentTenantsRes = await request('GET', '/api/tenants', null, authHeader);
    const withLocked = currentTenantsRes.json.concat([{
      id: 'spa_locked_test',
      name: 'Spa Tạm Khóa',
      ownerPhone: '0933444555',
      plan: 'Gói 1 Tháng',
      expiredAt: futureMs,
      isActive: false,
      status: 'LOCKED',
      tempPin: '333444'
    }]);
    const addLockedRes = await request('POST', '/api/tenants', withLocked, authHeader);
    assert.strictEqual(addLockedRes.status, 200);
    const lockedSync = await request('POST', '/api/system/ai-config/sync', {
      tenantId: 'spa_locked_test',
      phone: '0933444555',
      pin: '333444'
    });
    assert.strictEqual(lockedSync.status, 403);
    assert.strictEqual(lockedSync.json.success, false);
    console.log('✓ Test 6c: System AI Config validation, redaction & /api/system/ai-config/sync (active/Root Admin 200, invalid 401, locked 403)');

    // 7. Delete single & delete all -> restart stays empty [] + coldStartEmpty flag
    const delAll = await request('DELETE', '/api/tenants?all=true', null, authHeader);
    assert.strictEqual(delAll.status, 200);
    assert.strictEqual(delAll.json.count, 0);
    const deletedStatus = await request('GET', '/api/tenants/status?phone=0911222333&tenantId=spa_active');
    assert.strictEqual(deletedStatus.json.notFound, true);
    assert.strictEqual(deletedStatus.json.coldStartEmpty, false, 'Explicitly deleted tenant must NOT set coldStartEmpty');

    // 8. Static security checks (Path traversal, NTFS ADS, sensitive JSON files, 1MB payload limit)
    const pt = await request('GET', '/..%2fserver.js');
    assert.strictEqual(pt.status, 403);
    const tj = await request('GET', '/tenants.json');
    assert.strictEqual(tj.status, 403);
    const pj = await request('GET', '/portal-config.json');
    assert.strictEqual(pj.status, 403);
    const aj = await request('GET', '/ai-config.json');
    assert.strictEqual(aj.status, 403);
    const ads = await request('GET', '/tenants.json::$DATA');
    assert.strictEqual(ads.status, 403);
    console.log('✓ Test 7 & 8: Chặn Path Traversal, NTFS ADS, và truy cập trực tiếp file JSON nhạy cảm (403)');

    // 9. Restart server with [] and verify it stays []
    proc.kill();
    await new Promise(r => setTimeout(r, 400));
    proc = await startServer();
    const afterRestart = await request('GET', '/api/tenants');
    assert.deepStrictEqual(afterRestart.json, []);
    const storageRes = await request('GET', '/api/status/storage');
    assert.strictEqual(storageRes.status, 200);
    assert.strictEqual(storageRes.json.storageMode, 'local-ephemeral');
    console.log('✓ Test 9: Restart server với [] không tự hồi sinh cơ sở mẫu & /api/status/storage hoạt động chuẩn');

    // 9b. aiConfig survives restart and supports clean clearing (apiKey: "")
    const devLoginAfterRestart = await request('POST', '/api/dev/login', { pin: DEV_PIN });
    assert.strictEqual(devLoginAfterRestart.status, 200);
    const authAfterRestart = { Authorization: `Bearer ${devLoginAfterRestart.json.token}` };
    const aiAfterRestart = await request('GET', '/api/system/ai-config', null, authAfterRestart);
    assert.strictEqual(aiAfterRestart.status, 200);
    assert.strictEqual(aiAfterRestart.json.apiKey, 'AIzaSyTestBackendPersistence_123456789');
    assert.strictEqual(aiAfterRestart.json.model, 'gemini-2.5-flash');
    assert.strictEqual(aiAfterRestart.json.lastStatus, 'valid');

    const anonAfterRestart = await request('GET', '/api/system/ai-config');
    assert.strictEqual(anonAfterRestart.json.configured, true);
    assert.strictEqual(anonAfterRestart.json.hasKey, true);
    assert.strictEqual(anonAfterRestart.json.apiKey, '');

    const clearAiRes = await request('POST', '/api/system/ai-config', {
      apiKey: '',
      model: 'gemini-2.5-flash',
      lastStatus: 'unconfigured',
      lastError: ''
    }, authAfterRestart);
    assert.strictEqual(clearAiRes.status, 200);
    assert.strictEqual(clearAiRes.json.configured, false);
    assert.strictEqual(clearAiRes.json.hasKey, false);
    assert.strictEqual(clearAiRes.json.apiKey, '');

    const syncCleared = await request('POST', '/api/system/ai-config/sync', {
      phone: '0397772963',
      pin: DEV_PIN
    });
    assert.strictEqual(syncCleared.status, 200);
    assert.strictEqual(syncCleared.json.configured, false);
    assert.strictEqual(syncCleared.json.hasKey, false);
    assert.strictEqual(syncCleared.json.apiKey, '');
    console.log('✓ Test 9b: aiConfig bền vững qua restart & xóa khóa (apiKey: "") đồng bộ sạch');

    // 10. Real repo public/tenants.json is clean [] & public/ai-config.json has empty apiKey
    const realTenants = JSON.parse(fs.readFileSync(path.join(__dirname, 'public', 'tenants.json'), 'utf8'));
    assert.deepStrictEqual(realTenants, []);
    const realAiConfig = JSON.parse(fs.readFileSync(path.join(__dirname, 'public', 'ai-config.json'), 'utf8'));
    assert.strictEqual(realAiConfig.apiKey, '', 'public/ai-config.json must keep apiKey empty');
    console.log('✓ Test 10: public/tenants.json chuẩn sạch [] & public/ai-config.json không chứa API key thật');

    // 10b. .gitignore & secret-leak hygiene verification
    const gitignoreContent = fs.readFileSync(path.join(__dirname, '.gitignore'), 'utf8');
    ['.env', '.env.*', '*system_snapshot*.json', '*service-account*.json', '.tenant_backups/', '*.jks'].forEach((rule) => {
      assert.ok(gitignoreContent.includes(rule), `.gitignore must include rule: ${rule}`);
    });
    const publicJsonCombined = fs.readFileSync(path.join(__dirname, 'public', 'tenants.json'), 'utf8')
      + fs.readFileSync(path.join(__dirname, 'public', 'ai-config.json'), 'utf8');
    assert.ok(!/BEGIN PRIVATE KEY/.test(publicJsonCombined), 'Public JSON must not contain private key');
    assert.ok(!/AIzaSy[0-9A-Za-z_-]{20,}/.test(publicJsonCombined), 'Public JSON must not contain Gemini AIzaSy key');
    assert.ok(!/AQ\.Ab8[0-9A-Za-z_-]{15,}/.test(publicJsonCombined), 'Public JSON must not contain Gemini AQ key');
    console.log('✓ Test 10b: .gitignore chặn đủ file nhạy cảm & không lộ khóa bí mật trong file công khai');

    console.log('\n>>> TẤT CẢ 10 NHÓM KIỂM THỬ BACKEND & BẢO MẬT ĐỀU ĐẠT 100%! <<<');
  } finally {
    try { proc.kill(); } catch (_) {}
    cleanup();
  }
}

runTests().catch(err => {
  console.error('❌ TEST FAILED:', err);
  cleanup();
  process.exit(1);
});
