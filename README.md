# Pfive Tunnel (Android)

แอปพลิเคชัน Android (Kotlin + Jetpack Compose + Material 3) สำหรับจัดการรายการเซิร์ฟเวอร์ กฎการเชื่อมต่อ และค่าตั้งค่าของ Pfive Tunnel

## ข้อกำหนดเบื้องต้นในการ Build

ไฟล์ `app/build.gradle.kts` กำหนดให้ `debug` build type ใช้ keystore ที่ `${rootDir}/debug.keystore` (ไฟล์นี้อยู่ใน `.gitignore` และแพลตฟอร์ม AI Studio จะสร้างให้อัตโนมัติระหว่าง build)

หากคุณ `clone` โปรเจกต์นี้ไปรันบนเครื่องตัวเองหรือใน CI นอกสภาพแวดล้อม AI Studio และยังไม่มีไฟล์ `debug.keystore` ที่ root ของโปรเจกต์ ให้สร้างไฟล์นี้ก่อนรัน `./gradlew :app:assembleDebug` โดยไม่จำเป็นต้องแก้ไข `signingConfigs` ใน `app/build.gradle.kts`:

### วิธีที่ 1: คัดลอกจาก Android Debug Keystore มาตรฐาน
```bash
cp ~/.android/debug.keystore ./debug.keystore
```

### วิธีที่ 2: สร้าง `debug.keystore` ใหม่ด้วย `keytool`
```bash
keytool -genkeypair -v \
  -keystore debug.keystore \
  -storepass android \
  -alias androiddebugkey \
  -keypass android \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"
```

> หมายเหตุ: ห้าม commit ไฟล์ `debug.keystore` หรือ upload keystore ขึ้น Git (`.gitignore` มี `debug.keystore` อยู่แล้ว)

## คำสั่ง Build และ Test

```bash
# Build Debug APK
./gradlew :app:assembleDebug

# รัน Unit Test และ Robolectric UI Test ทั้งหมด
./gradlew :app:testDebugUnitTest
```

สำหรับ `release` build จะอ่านค่าผ่านตัวแปรสภาพแวดล้อม:
- `KEYSTORE_PATH` (ค่าเริ่มต้น `${rootDir}/my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`

## สถานะความสามารถปัจจุบัน

- **UI & การจัดการข้อมูลในเครื่อง:** ครบ 4 หน้าจอ (`หน้าหลัก`, `เซิร์ฟเวอร์`, `กฎ`, `ตั้งค่า`) บันทึกด้วย `DataStore Preferences` + `Moshi` และปิด Cloud Backup (`android:allowBackup="false"`)
- **การวัดการเชื่อมต่อเซิร์ฟเวอร์:** ทดสอบการเชื่อมต่อ TCP ไปยัง `host:port` ของเซิร์ฟเวอร์ที่มี host จริง (เซิร์ฟเวอร์ที่ยังไม่ระบุ host จะแสดง `"ไม่ได้ตั้งค่า"`)
- **การเชื่อมต่อ VPN จริง:** ยังไม่ได้เชื่อมต่อ Android `VpnService` และ `sing-box` core การตั้งค่าเครือข่ายบางรายการ (`tunMode`, `bypassLan`, `dnsPreset`, `ipv6Enabled`, `muxEnabled`) จึงถูกระบุว่า `"ยังไม่มีผล"` จนกว่าจะเชื่อมต่อ engine จริงในขั้นตอนถัดไป
