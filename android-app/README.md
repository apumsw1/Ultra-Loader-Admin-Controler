# ULTRA LOADER ADMIN — Native Android Control Center

## Existing-System Compatibility Report

Inspected Panel URL: `https://ultra-loader.ultraloader.workers.dev/`

### Architecture & Authentication
- **Backend**: Cloudflare Workers + Cloudflare D1 (CORS enabled, JSON over HTTPS).
- **Auth**:
  - `POST /api/admin/login` (`{ password }`) → `{ ok: true, token }`
  - `POST /api/subadmin/login` (`{ username, password }`) → `{ ok: true, token }`
  - Protected endpoints expect `Authorization: Bearer <token>`.

### Verified Endpoint Mapping
- **Admin Keys**: `GET /api/admin/keys`, `POST /api/admin/keys/generate`, `POST /api/admin/keys/status`, `POST /api/admin/keys/upgrade`, `POST /api/admin/keys/reset`, `POST /api/admin/keys/delete`
- **Connected Devices**: `GET /api/admin/devices`
- **Subadmins**: `GET /api/admin/subadmins`, `POST /api/admin/subadmins`, `POST /api/admin/subadmins/balance`, `POST /api/admin/subadmins/password`, `POST /api/admin/subadmins/status`, `POST /api/admin/subadmins/delete`
- **Pricing & Rates**: `GET /api/admin/pricing`, `POST /api/admin/pricing/plan`, `POST /api/admin/pricing/plan/status`, `POST /api/admin/pricing/subadmin`
- **History & Ledger**: `GET /api/admin/wallet/transactions`, `GET /api/admin/key-transactions`
- **App Update**: `GET /api/admin/update`, `POST /api/admin/update`
- **Flash Pop-up**: `GET /api/admin/flash`, `POST /api/admin/flash`, `POST /api/admin/flash/upload` (multipart upload to GitHub Releases)
- **Subadmin**: `GET /api/subadmin/me`, `GET /api/subadmin/keys`, `POST /api/subadmin/keys/generate`, `GET /api/subadmin/pricing/preview`, `POST /api/subadmin/keys/upgrade`, `POST /api/subadmin/keys/reset`, `POST /api/subadmin/keys/status`, `POST /api/subadmin/keys/delete`, `GET /api/subadmin/wallet/transactions`, `GET /api/subadmin/key-transactions`

## Build Instructions (Android Studio)

1. Open the `android-app/` folder in Android Studio Ladybug or newer (JDK 17, Android SDK 35).
2. Let Gradle sync dependencies.
3. Build Debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`
4. Release APK Signing:
   - Generate a keystore (`keytool -genkey -v -keystore release.keystore ...`).
   - Configure `signingConfigs.release` in `app/build.gradle.kts` using environment variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) — never commit secrets.
   - Run `./gradlew assembleRelease`.
