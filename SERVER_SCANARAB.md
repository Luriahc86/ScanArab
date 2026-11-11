# Server ScanArab di Windows

Server ini memakai backend publik yang hanya mendengarkan `127.0.0.1:8011`,
PostgreSQL lokal, QARI dan NLLB. Tailscale Funnel (jika diaktifkan oleh pemilik
akun) meneruskan HTTPS ke backend publik. Backend pengembangan di port 8001
tetap terpisah. Alamat HTTPS untuk build pada perangkat ini:
`https://komptinggi3.tailf3e842.ts.net`.

APK rilis langsung: `https://komptinggi3.tailf3e842.ts.net/uploads/scanarab-resmi.apk`.
Periksa koneksi dari jaringan seluler sebelum dibagikan: pada pemeriksaan awal,
satu relay DNS publik berhasil tetapi relay lainnya gagal menyelesaikan TLS
dari komputer ini. Hasil tersebut belum membuktikan kondisi semua jaringan.

## Menghidupkan dan memeriksa

Tugas Windows `ScanArab-Server` menjalankan `server_supervisor.ps1` setelah
akun Windows ini login. Skrip menunggu Docker/PostgreSQL dan memulai kembali
proses yang berhenti; keberadaan port saja tidak membuktikan AI selalu sehat.
Docker Desktop, server dan GPU mungkin memerlukan sesi pengguna yang login.
Setelah restart komputer, login Windows dan periksa layanan:

```powershell
Get-ScheduledTask -TaskName ScanArab-Server,ScanArab-Backup
Invoke-RestMethod http://127.0.0.1:8011/api/v1/health
Invoke-RestMethod http://127.0.0.1:8002/ready
& 'C:\Program Files\Tailscale\tailscale.exe' funnel status
```

Log supervisor ada di `backend/logs/server/`. Listrik dan internet tetap
dibutuhkan; pemulihan tanpa login atau ketersediaan 100% tidak dijamin.

## APK dan kunci

APK rilis bertanda tangan dibangun dengan `frontend/scripts/build_release.ps1`.
Nama paketnya `com.example.siarab`, berbeda dari paket debug `.debug`. Jika
paket yang sama sebelumnya ditandatangani kunci lain, Android tidak akan
menganggapnya pembaruan; jangan hapus aplikasi atau datanya tanpa memastikan
cara memulihkan data dan kunci aslinya.

Keystore dan password terenkripsi berada di `frontend/.release-signing/` dan
diabaikan Git. **Jangan commit atau kirim file ini ke publik.** Password
dienkripsi oleh Windows untuk akun pengguna ini, sehingga tidak otomatis bisa
dipulihkan di komputer lain. Simpan cadangan keystore dan password yang dapat
dipulihkan di penyimpanan rahasia terpisah sebelum memakai aplikasi secara luas.
Kehilangan kunci dapat menghalangi pembaruan aplikasi.

## Backup

Tugas `ScanArab-Backup` membuat ZIP lokal di `server-backups/` tiap hari pukul
03.00 saat akun Windows tersedia. ZIP memuat dump PostgreSQL dan file gambar
soal, bukan model AI atau file `.env`. Dump diperiksa dengan `pg_restore --list`
dan isi ZIP diperiksa setelah dibuat. Folder diabaikan Git, tetapi backup **tidak
dienkripsi** dan masih berada di komputer yang sama; salin secara aman ke
perangkat lain dan uji pemulihan sebelum mengandalkannya.

## Batasan sebelum dipakai luas

- Fitur lupa kata sandi pada server publik dinonaktifkan sampai layanan email
  tersedia; pengguna akan mendapat pesan bahwa fitur belum tersedia.
- Tailscale Funnel harus disetujui pemilik akun, dan ketersediaannya bergantung
  pada Tailscale, sambungan internet, perangkat serta batas bandwidth Funnel.
- Model NLLB memiliki lisensi CC-BY-NC-4.0; tinjau penggunaan komersial.
- Aplikasi ini belum otomatis tersedia di Google Play. Distribusi di luar Play
  dan pembaruan harus memakai kunci yang sama.
