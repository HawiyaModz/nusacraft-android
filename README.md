# NusaCraft Android APK — siap build

Project ini sudah diarahkan ke server:
`https://game.jaypay.my.id`

## Cara paling mudah membuat APK tanpa memasang Android Studio

1. Buat repository baru di GitHub.
2. Upload seluruh ISI folder ZIP ini ke repository (termasuk folder `.github`).
3. Buka tab **Actions**.
4. Pilih workflow **Build NusaCraft APK**.
5. Klik **Run workflow** jika workflow belum berjalan otomatis.
6. Tunggu sampai status workflow hijau / sukses.
7. Buka hasil workflow, bagian **Artifacts**, lalu unduh `NusaCraft-APK`.
8. Ekstrak artifact ZIP. Di dalamnya ada `app-debug.apk`.
9. Kirim `app-debug.apk` ke HP Android, izinkan instalasi dari sumber tersebut, lalu install.

## Jika menggunakan Android Studio

1. Open folder project ini (folder yang berisi `settings.gradle`).
2. Gunakan JDK 17.
3. Pastikan Android SDK Platform 34 dan Build Tools 34.0.0 terpasang.
4. Tunggu Gradle Sync.
5. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Hasil: `app/build/outputs/apk/debug/app-debug.apk`.

## Informasi

- Nama aplikasi: NusaCraft
- Application ID: `com.nusacraft.game`
- Server default: `https://game.jaypay.my.id`
- Orientasi: landscape
- Mikrofon: diminta saat fitur voice digunakan
- APK debug untuk pengujian / distribusi terbatas. Untuk Play Store, buat signed release AAB/APK.

Game dimuat dari VPS. Jika game diperbarui di VPS, konten yang dimuat aplikasi mengikuti versi server.
