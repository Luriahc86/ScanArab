# Finalisasi frontend Android ScanArab

Laporan implementasi dan validasi Android: 28–29 Oktober 2026. Tinjauan backend terbaru: 5 November 2026, dijelaskan di bawah. Semua perubahan oleh frontend berada di `frontend/`. Backend, AI, database, role akun, endpoint, dan konfigurasi server tidak diubah atau dijalankan oleh pekerjaan frontend ini. Tidak ada seed, migrasi, akun admin hardcode, bypass login, ataupun mode demo baru.

## Pembaruan backend 5 November 2026

**Kesimpulan:** masalah sintaks scan yang dilaporkan sebelumnya sudah diperbaiki, dan import `Literal` yang diperlukan schema scan sudah ditambahkan. Delapan kebutuhan API dalam bagian [kontrak untuk tim backend](#kontrak-yang-perlu-disampaikan-ke-tim-backend) belum mendapat implementasi tambahan. Scan secara keseluruhan masih belum dapat ditandai selesai.

Pemeriksaan memakai checkout lokal `90cc7ac` (merge PR #21), dengan perubahan backend `65059ae` dibanding `78e67d4` (versi setelah pekerjaan frontend masuk). `git diff 78e67d4..HEAD -- backend` hanya menunjukkan perubahan pada `app/api/v1/endpoints/recognize.py` dan `app/schemas/recognize.py`. Router, OpenAPI, API admin, schema kuis, layanan email, serta script pemberian role tidak berubah. Tinjauan ini tidak memverifikasi versi deployment atau perubahan remote yang belum masuk checkout lokal.

### Perubahan yang dapat dicentang

- [x] **Blok `if` kosong pada scan diperbaiki.** Baris `if not harakat:` yang sebelumnya menyebabkan `IndentationError` dihapus oleh backend. Pemeriksaan `ast.parse` terhadap 66 file Python di `backend/app` kini tidak menemukan kesalahan sintaks. Ini membuktikan sintaks dapat dibaca, bukan bahwa seluruh import, koneksi database, atau endpoint berhasil dijalankan.
- [x] **Import `Literal` untuk schema scan ditambahkan.** [Schema respons](../backend/app/schemas/recognize.py) sekarang mengimpor `Literal` yang dipakai oleh `harakat_status`. Field tersebut sudah ada sebelum update ini; perubahan terbaru memperbaiki import, bukan menambahkan fitur scan baru.

### Checklist kebutuhan yang masih terbuka

Kotak di bawah berarti kebutuhan API sudah lengkap pada kode yang diperiksa; pengujian backend nyata dicatat terpisah. Ketersediaan sebagian fungsi belum cukup untuk menutup satu kebutuhan.

- [ ] **CRUD bank soal:** belum ada route list/detail/create/update/delete untuk bank Pilihan Ganda maupun Matching Gambar pada [router](../backend/app/api/v1/api.py) dan [OpenAPI](../backend/openapi.json). `GET /quiz/vocab` tetap membangkitkan soal dari kamus, bukan mengelola bank soal admin.
- [ ] **Total gabungan 40–70:** belum ada metadata jumlah seluruh bank gabungan, batas maksimum 70, atau error penolakan batas bank. Pagination akun/kamus dan `limit` jumlah soal kuis bukan pengganti metadata ini.
- [ ] **Gambar soal:** belum ada `image_id`/`image_url`, unggah multipart untuk ID soal, aturan validasi gambar soal, atau kontrak mempertahankan gambar lama. Multipart `image` di `/recognize` dipakai untuk OCR, bukan unggah gambar bank soal.
- [ ] **Kuis matching:** [schema kuis](../backend/app/schemas/quiz.py) tetap hanya menerima `arabic_to_indonesian` dan `indonesian_to_arabic`, dengan `selected_answer` berupa teks. Belum ada pengambilan pasangan bergambar atau penilaian berdasarkan ID gambar/pasangan. `question_id` yang ada hanya nomor urut dalam sesi kuis.
- [ ] **Hapus akun permanen, jika dibutuhkan:** [endpoint admin](../backend/app/api/v1/endpoints/admin_users.py) masih menetapkan `is_active=false` dan mencabut sesi. Penonaktifan sudah tersedia serta dipakai frontend; penghapusan data permanen belum tersedia.
- [ ] **Email reset atau kegagalan layanan yang jelas:** [layanan notifikasi](../backend/app/services/notification_service.py) masih hanya mencatat token atau memakai mode uji. [Endpoint forgot-password](../backend/app/api/v1/endpoints/auth.py) tetap memberikan respons sukses bersyarat tanpa bukti pengiriman email. Belum ada pengiriman email maupun error khusus layanan email tidak tersedia.
- [ ] **Foto profil:** belum ada endpoint upload atau field avatar URL. Ini tetap kebutuhan bersyarat; frontend menggunakan inisial dan tidak menyediakan unggah foto.
- [ ] **Idempotensi:** scan dan submit kuis belum menerima kunci idempotensi. Pencegahan klik berulang di frontend tidak menjamin request yang diulang setelah timeout hanya disimpan sekali oleh server.

### Fitur lama dan status akun

`user.role` pada login/profil, `GET /admin/users`, proteksi akun admin, serta `DELETE /admin/users/{id}` untuk penonaktifan **sudah tersedia sebelum update terbaru**. Frontend sudah memetakan kontrak tersebut, tetapi keberhasilan terhadap backend nyata belum diverifikasi. Backend juga memiliki POST/PATCH akun sejak versi sebelumnya; UI tambah/edit akun tetap tidak termasuk lingkup yang diminta.

Judul commit `65059ae` menyebut penambahan akun admin. Diff hanya membuktikan dua perbaikan kode scan, bukan isi database. Script [make_admin.py](../backend/app/db/make_admin.py) juga tidak berubah. Karena tidak ada login nyata yang berhasil pada tinjauan ini, keberadaan, password, dan role akun admin/user tidak ditandai selesai. Tidak ada akun dibuat, role diubah, atau kredensial ditulis ke dokumentasi/source pada pemeriksaan ini.

### Masalah scan yang masih perlu ditangani backend

1. **Referensi `img_meta` belum terdefinisi.** [Endpoint recognize](../backend/app/api/v1/endpoints/recognize.py) membaca `img_meta["processed_dimensions"]` dan `img_meta["bytes_saved"]` pada baris 180–181, tetapi variabel tersebut tidak pernah diisi atau diimpor. Jalur yang mencapai penyusunan metadata ini akan gagal. `db.commit()` berada sebelum bagian tersebut, sehingga error respons juga tidak boleh dianggap sebagai bukti bahwa scan belum tersimpan. Temuan ini berasal dari analisis kode, bukan percobaan scan nyata.
2. **README backend belum selaras dengan implementasi scan.** README menyebut HTTP 207/`partial_success`, `translation_status`, `translation_error_code`, dan `meta.latency`. Handler/schema saat ini tidak mengembalikan kontrak tersebut; variabel status lokal tidak diteruskan ke respons. Pengujian AI yang tersedia juga merujuk `TranslationResult` dan `translate_arabic_to_indonesian_with_metadata` yang tidak ada pada implementasi layanan/handler saat ini. Isi tes dibaca, bukan dijalankan; keberadaan tes tidak dijadikan bukti kelulusan.
3. **OpenAPI scan perlu diselaraskan oleh backend.** Schema source memiliki `harakat_status`, tetapi schema `RecognizeResponseData` di `openapi.json` belum mencantumkannya. OpenAPI juga belum mendokumentasikan respons 207. Tim backend perlu memastikan kontrak yang benar-benar dikirim sebelum frontend menambah penanganan hasil parsial.

Ketiga temuan tersebut belum diperbaiki dalam pekerjaan ini karena lingkupnya pemeriksaan dan pembaruan dokumentasi frontend.

### Dampak pada pekerjaan frontend berikutnya

- Tidak ada endpoint baru pada update ini yang membuka integrasi CRUD soal, penghitung bank, unggah gambar, atau matching. Kontrol frontend terkait tetap menunggu kontrak backend; checklist tidak ditutup berdasarkan judul commit.
- Setelah backend yang berjalan tersedia, uji login normal dan `auth/me` untuk memastikan akun serta role, lalu daftar akun, profil, riwayat, statistik, dan kuis pilihan ganda melalui kontrak yang sudah ada.
- Scan perlu perbaikan `img_meta` serta kepastian kontrak respons. Jika backend akhirnya menyediakan HTTP 207/`partial_success`, frontend perlu menyesuaikan `apiCall`, DTO, dan tampilan agar hasil OCR dengan terjemahan gagal tetap ditampilkan secara benar. Saat ini `apiCall` hanya menerima envelope `status == "success"`; penyesuaian ini belum dilakukan pada tinjauan dokumentasi.

### Verifikasi yang benar-benar dilakukan pada 5 November 2026

- Membandingkan diff Git, router yang terdaftar, handler, model respons, OpenAPI, dan kode frontend terkait; tidak mengimpor atau menjalankan aplikasi backend.
- Memeriksa sintaks dengan `ast.parse` terhadap **66 file Python: tidak ada kesalahan sintaks**. Versi lama endpoint scan dibandingkan dan masih menghasilkan kesalahan indentasi pada pemeriksaan versi tersebut. Tidak dibuat bytecode/cache, seed, atau migrasi.
- GET nyata baca-saja ke `http://127.0.0.1:8000/api/v1/health` dan `http://127.0.0.1:8001/api/v1/health` **keduanya gagal terhubung**. Port 8001 juga diperiksa karena disebut sebagai alternatif backend pada README. Tidak ada fitur yang baru terbukti berhasil pada runtime dari pemeriksaan ini; URL deployment lain belum diberikan.
- Tidak melakukan login, membuat akun, mengubah role, mengunggah gambar, atau menjalankan request mutasi. Build Android, tes unit/instrumentasi, serta suite tes backend **tidak dijalankan ulang**, karena perubahan kali ini hanya dokumentasi. Hasil Android di bagian akhir laporan merupakan bukti historis 28–29 Oktober, bukan hasil pengujian ulang backend terbaru.

## Implementasi

- Kotlin, Compose, Retrofit, OkHttp, dan penyimpanan sesi SharedPreferences yang sudah digunakan project dipertahankan.
- Bypass login lama dikeluarkan dari navigasi. Login membaca `user.role`; `is_admin` hanya menjadi fallback jika `role` tidak ada. Role yang tidak dikenal tidak membuka halaman berizin. Sesi tersimpan diperiksa melalui `auth/me` sebelum navigasi; gangguan jaringan mempertahankan sesi dan menawarkan retry. Penolakan autentikasi/akun nonaktif membersihkan sesi. Logout memanggil server dan selalu membersihkan sesi lokal, termasuk saat request dibatalkan.
- Panel admin memiliki Manajemen Soal, Manajemen Akun, dan Keluar. Daftar akun memakai pagination server. Admin tidak mempunyai aksi hapus; user dapat dinonaktifkan setelah konfirmasi. Tombol dikunci selama request; kegagalan mempertahankan data daftar. **DELETE akun pada kontrak saat ini hanya menonaktifkan akses, tidak menghapus data secara permanen.** UI menyampaikan hal tersebut.
- Halaman Manajemen Soal memiliki tab Pilihan Ganda/Matching Gambar serta susunan field yang diminta. Kontrol mutasi dinonaktifkan karena kontrak bank soal dan gambar belum tersedia. Jumlah bank ditampilkan sebagai belum tersedia; jumlah kosakata kamus tidak diperlakukan sebagai jumlah bank soal. Acuan 40–70 dijelaskan sebagai total gabungan.
- Pilihan ganda selalu memuat soal dan opsi dari API. Sesi baru memuat kembali soal. Hasil hanya dinyatakan tersimpan setelah respons submit berhasil; error memiliki retry dan permintaan ganda dari tombol dicegah. Skor akhir memakai hasil server. Matching tidak lagi memainkan bank lokal atau menilai arti/transliterasi; halaman menjelaskan ketidaktersediaan layanan gambar.
- Beranda: Scan hari ini berasal dari `stats/me.week.days`, tanpa target/progress target. Kartu kosakata memenuhi lebar; kartu soal dihilangkan. Aktivitas mingguan dipertahankan. Hanya tombol Mulai Scan pada kartu scan yang bernavigasi.
- Profil: avatar inisial, ringkasan kosakata saja, tanpa unggah foto. Profil dibaca ulang dari API; edit nama dan perubahan password tetap melalui server. Statistik hanya kosakata, total scan, aktivitas mingguan.
- Riwayat: pencarian dan pagination API, pemuatan detail berdasarkan ID, konfirmasi hapus, retry, serta daftar dimuat kembali setelah berhasil.
- Reset password: input kode email, kata sandi baru 8–72 karakter, dan konfirmasi; kirim `token`/`new_password`. Kegagalan permintaan tidak membuka halaman sukses. Teks sukses permintaan bersifat bersyarat karena backend belum memastikan pengiriman email.
- Scan tetap memakai kamera/galeri dan multipart `image`, JPEG hasil konversi gambar, batas bawaan backend 5 MB, serta timeout. `meta.ocr_mode` diteruskan ke tampilan; mode mock diberi keterangan hasil contoh. Tema halaman hasil mengikuti aplikasi.
- Root mengonsumsi inset status/navigation bar sekali. Latar inset navigation bar sama dengan surface bottom bar; border bawah dihilangkan. Kontras otomatis navigation bar dinonaktifkan pada Android yang mendukung. Tema mengikuti sistem saat belum dipilih dan pilihan tema disimpan.
- Hasil pengujian emulator memerlukan pembaruan CameraX ke 1.6.2 dan graphics-path ke 1.1.0 agar native library mendukung halaman 16 KB. Dependensi instrumentasi Espresso 3.7.0/ext.junit 1.3.0 menggantikan versi lama yang gagal mengakses InputManager pada Android 37. Rujukan versi/perbaikan: [CameraX](https://developer.android.com/jetpack/androidx/releases/camera), [Graphics Path](https://developer.android.com/jetpack/androidx/releases/graphics#graphics-path), [AndroidX Test](https://developer.android.com/jetpack/androidx/releases/test#espresso-3.7.0).

Bank lokal lama di `QuizData.kt` tidak dipakai oleh alur kuis. File tersebut tetap dipertahankan; tidak dilakukan penghapusan file atau cleanup project.

## Pemetaan kontrak yang tersedia

Seluruh path di tabel relatif terhadap `/api/v1/`. Header `Authorization: Bearer <access_token>` diambil dari sesi pada setiap request. Respons memakai `{status, code, message, data, meta}`, kecuali health.

| Fitur | Endpoint/metode dan data penting | State/frontend |
|---|---|---|
| Login/registrasi | `POST auth/login` (`identifier`, `password`, `device_info`); `POST auth/register` | token/session_id disimpan, role dari `data.user` |
| Validasi sesi/profil | `GET auth/me`; `PUT auth/profile` (`full_name`) | gate sebelum navigasi; nama diperbarui setelah sukses |
| Logout/password | `POST auth/logout` (`all_devices:false`); `POST auth/change-password` | hapus sesi lokal / simpan token pengganti |
| Reset | `POST auth/forgot-password` (`email`); `POST auth/reset-password` (`token`, `new_password`) | error server dipertahankan, validasi konfirmasi di UI |
| Akun admin | `GET admin/users?page&limit&search`; `DELETE admin/users/{user_id}` | `data.items`, `data.pagination`; DELETE mengembalikan user nonaktif |
| Scan | `POST recognize`, multipart file bernama `image` | `data.scan_id`, `translation`, `harakat`, `confidence_score`, `meta.ocr_mode` |
| Riwayat | `GET history?page&limit&search`; `GET/DELETE history/{id}` | pagination server, `vocab` boleh null, detail dari API |
| Pilihan ganda | `GET quiz/vocab?limit=10&question_type=arabic_to_indonesian&source=all` | prompt/transliterasi/options dari API; jumlah dapat kurang dari limit |
| Submit kuis | `POST quiz/submit`, `answers[{word_id,question_type,selected_answer}]` | respons `total`, `correct`, `score`; retry manual |
| Performa | `GET quiz/summary` | recent = 10 jawaban terakhir, bukan sesi terakhir |
| Statistik | `GET stats/me?week_offset=0` | `total_scans`, `unique_words`, `week.days` |

Konfigurasi URL mendukung `-PSCANARAB_API_URL`, environment `SCANARAB_API_URL`, kemudian `frontend/local.properties`; default emulator `http://10.0.2.2:8000/api/v1/`. URL harus menyertakan prefix API. HP fisik memerlukan URL host yang dapat dijangkau perangkat. Release hanya mengizinkan HTTPS. Tidak ada alamat deployment produksi yang diberikan dalam sesi ini.

`SCANARAB_STATS_UTC_OFFSET` mengikuti `TIMEZONE_OFFSET_HOURS` backend; default 7 (WIB), sehingga perhitungan Scan hari ini tidak salah ketika zona HP berbeda. Ini konfigurasi frontend, bukan perubahan zona server.

## Kontrak yang perlu disampaikan ke tim backend

Berikut **kebutuhan/usulan**, bukan endpoint yang sudah ada dan bukan request yang dikirim aplikasi. Daftar ini diperiksa ulang pada 5 November 2026 dan masih terbuka; status per kebutuhan tercatat pada checklist pembaruan di atas:

| Kebutuhan | Kontrak yang perlu disepakati |
|---|---|
| Bank soal admin | Endpoint list/detail/create/update/delete terotorisasi admin, misalnya `/admin/questions` dan `/admin/questions/{id}`; discriminator tipe yang jelas; ID stabil; field tulisan Arab, arti Indonesia/jawaban benar dan transliterasi untuk pilihan ganda. Opsi jawaban dikelola/dikirim server. |
| Jumlah bank gabungan | Metadata total kedua jenis di seluruh pagination, idealnya `total_questions`, `minimum_questions=40`, `maximum_questions=70`, plus error terstruktur saat batas maksimum ditolak. Jangan memakai total satu halaman atau total kamus kosakata. |
| Matching dan gambar | Soal dengan tulisan Arab, `question_id`, `image_id`, `image_url`. Endpoint unggah multipart untuk ID soal yang sudah dibuat; nama field, tipe MIME, ukuran maksimum, dan bentuk URL relatif/absolut harus ditentukan. Edit tanpa file baru harus mempertahankan gambar lama. Respons create harus mengembalikan ID agar retry unggah tidak membuat soal duplikat. Belum ada upload atau retry upload yang dapat dihubungkan pada kontrak saat ini. |
| Kuis matching | Endpoint mengambil minimal 4 pasangan bergambar dan endpoint submit yang menerima ID soal/pasangan dan ID gambar pilihan. Tidak bisa memakai dua enum pilihan ganda yang tersedia (`arabic_to_indonesian`, `indonesian_to_arabic`) untuk menilai matching gambar. |
| Hapus akun permanen | Jika penghapusan data memang diwajibkan, butuh endpoint/semantik berbeda yang disepakati tim backend. DELETE saat ini hanya `is_active=false`; frontend tidak melakukan penghapusan langsung database. |
| Foto profil | Belum ada endpoint upload/avatar URL. UI upload foto tidak tersedia. |
| Pengiriman reset email | `notification_service.py` saat ini mencatat token ke log (atau respons mode uji) dan tidak mengirim email. Backend perlu benar-benar mengirim atau mengembalikan error terstruktur saat layanan tidak tersedia. Frontend tidak membaca log token, mengonfigurasi SMTP, atau menyatakan pengiriman email pasti berhasil. |
| Idempotensi | Submit kuis dan scan belum menyediakan kunci idempotensi. Retry manual setelah timeout bisa menemukan request pertama sebenarnya telah disimpan server. Frontend menonaktifkan retry otomatis OkHttp dan tombol berulang, tetapi jaminan exactly-once membutuhkan dukungan server. |

**Temuan lama sudah ditutup pada tingkat sintaks:** kesalahan indentasi `backend/app/api/v1/endpoints/recognize.py:86` yang ditemukan pada 28–29 Oktober diperbaiki oleh divisi backend pada commit `65059ae`. Import `Literal` untuk schema juga sudah ditambahkan. Status keseluruhan scan tetap terbuka karena masalah `img_meta`, ketidaksesuaian dokumentasi respons, dan belum adanya verifikasi runtime, sebagaimana dirinci pada pembaruan 5 November di atas.

## Bukti dan batas verifikasi Android 28–29 Oktober 2026

Bagian ini mempertahankan hasil implementasi terdahulu. Pemeriksaan dokumentasi 5 November tidak menjalankan ulang build atau pengujian Android berikut.

- Request nyata baca-saja `GET http://127.0.0.1:8000/api/v1/health` dan `GET .../vocabulary?page=1&limit=1` gagal terhubung. Bukti: `validation/backend-readonly-probe.json`. **Belum ada fitur yang terbukti berhasil terhubung ke backend ScanArab sungguhan dalam sesi ini.**
- Pemetaan endpoint di atas diverifikasi terhadap source backend dan OpenAPI lokal. Pengujian MockWebServer memeriksa kontrak frontend, bukan deployment backend. Tidak ada pengujian create/edit/delete terhadap data backend nyata.
- `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest`: **BUILD SUCCESSFUL**. Unit test: 29 lulus, 2 tes integrasi live dilewati. Lint: 0 error, 47 warning (antara lain dependency, ExifInterface lama, naming, resource tidak terpakai). Tidak dilakukan cleanup untuk menghilangkan warning. Log: `validation/build-compatibility.log`; ringkasan: `validation/unit-test-summary.json`, `validation/lint-summary.json`.
- Pemeriksaan `python validation/check_native_alignment.py app/build/outputs/apk/debug/app-debug.apk` lulus untuk keenam library native arm64-v8a/x86_64, termasuk alignment ELF dan posisi library di ZIP APK. Bukti: `validation/native-alignment.json`. Emulator melaporkan `getconf PAGE_SIZE = 16384`.
- Instrumentasi dijalankan langsung dengan `adb -s emulator-5556 shell am instrument -w com.example.siarab.test/androidx.test.runner.AndroidJUnitRunner`: **OK (5 tests)** pada Pixel 7/API 37 (Android 17), 16 KB. Empat tes perilaku mencakup tombol scan vs area kartu di dua tema, kegagalan/retry submit kuis dan pemuatan sesi kuis baru, gate sesi sampai server mengonfirmasi role, serta kegagalan penghapusan akun dan tidak adanya tombol hapus admin. Satu tes konteks aplikasi bawaan juga lulus. Data/server dalam tes ini khusus fixture instrumentasi/MockWebServer, bukan akun/backend produksi. Bukti: `validation/instrumentation-final.log`.
- Emulator dijalankan headless, read-only, tanpa memuat/menyimpan snapshot. Pengujian awal sempat gagal karena Espresso lama; kegagalan tersebut diperbaiki dan tes diulang sampai lulus. Tidak ada bypass login untuk menjalankan APK aplikasi.
- APK final dibuka langsung ke login normal dan ditinjau secara visual pada tema terang/gelap. Screenshot: `validation/login-final-light.png` dan `validation/login-final-dark-ready.png`. Tidak ada peringatan kompatibilitas 16 KB pada peluncuran APK final; pemeriksaan log AndroidRuntime tidak menampilkan crash. UIAutomator pada image emulator ini sempat mengembalikan root kosong; peninjauan visual menggunakan screenshot sistem yang berhasil diambil.
- Build awal setelah sesi dilanjutkan menemui Java dari ekstensi editor yang tidak memiliki `jlink`, lalu batas memori mesin. Build akhir memakai JDK 25 lengkap yang sudah terpasang, satu worker, heap 1 GB, serta kompilasi Kotlin in-process. Tidak mengubah instalasi Java atau server. Opsi tambahan build: `--no-daemon --max-workers=1 -Dorg.gradle.jvmargs="-Xmx1024m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8" -Pkotlin.compiler.execution.strategy=in-process`; deteksi toolchain diarahkan ke JDK lengkap melalui `org.gradle.java.installations.paths` untuk eksekusi ini.
- Tes integrasi publik baca-saja tersedia melalui `-PSCANARAB_TEST_API_URL=...`. Tes perjalanan pengguna lama yang memutasi data tetap dipertahankan tetapi juga memerlukan opt-in `-PSCANARAB_ALLOW_MUTATION_TESTS=true`; hanya untuk environment dan data uji yang telah diizinkan. Tidak diaktifkan dalam sesi ini.

Yang belum diverifikasi end-to-end di emulator/perangkat dengan backend nyata: login akun user/admin, logout/revokasi server, CRUD/profil/password/reset email, statistik dan riwayat akun nyata, scan kamera/galeri sampai OCR, serta pemuatan gambar matching. Tampilan bottom bar/system gesture area pada seluruh halaman setelah login dan pada navigasi tiga tombol masih memerlukan pemeriksaan manual dengan akun uji; tes dua tema saat ini memverifikasi interaksi komponen Beranda, bukan seluruh variasi system bar. CRUD soal, jumlah bank global, upload/retry gambar, dan submit pasangan matching tetap terhalang kontrak API yang belum tersedia.

APK debug hasil build: `app/build/outputs/apk/debug/app-debug.apk`. APK ini menggunakan URL emulator bawaan; untuk perangkat fisik/deployment gunakan konfigurasi URL frontend yang sesuai, tanpa menyimpan kredensial dalam source.

SHA-256 APK: `6978D942A73BCC03AE6F9519C087E1BBB49D2DF4B0FBB4E8F021780BC781908D`.
