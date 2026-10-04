# Teks pengantar yang tampil di bagian atas halaman Swagger (/docs). Ini "halaman depan"
# kontrak API untuk tim FE: cara autentikasi, bentuk respons, dan daftar kode error yang
# dibuat otomatis dari ERROR_CATALOG supaya selalu sinkron dengan kode.

from app.core.errors import ERROR_CATALOG

_INTRO = """
Kontrak API backend SiARAB / MufradatAR. Semua endpoint berada di bawah `/api/v1`.

### Bentuk respons
**Sukses**
```json
{"status": "success", "code": 200, "message": "...", "data": { ... }, "meta": {"timestamp": "..."}}
```
**Gagal** (semua error, termasuk validasi, rate limit, dan server error)
```json
{"status": "error", "code": 401, "error_code": "TOKEN_INVALID", "message": "...",
 "errors": null, "meta": {"timestamp": "...", "request_id": "ab12cd34"}}
```
- Pakai `error_code` untuk logika di aplikasi; `message` boleh langsung ditampilkan ke user.
- `errors` hanya terisi pada `VALIDATION_ERROR`: daftar `{field, message}` per field yang salah.
- Waktu (`scanned_at`, `created_at`, dll.) selalu UTC; ubah ke waktu lokal di HP.

### Identitas pengguna
- **Login**: kirim header `Authorization: Bearer <access_token>` (klik tombol **Authorize** di kanan atas untuk mencoba di halaman ini).
- **Tamu**: buat sesi lewat `POST /session`, lalu kirim `session_id` (query untuk GET, form field untuk `/recognize`).
- Token dari register/login sudah terikat ke satu sesi, jadi user yang login **tidak perlu** `POST /session`.

### Wajib untuk FE
Setiap pemanggilan API harus menangani respons gagal dan timeout jaringan,
supaya layar loading tidak berputar selamanya. Minimal: tampilkan `message`, dan untuk
`TOKEN_INVALID` hapus token lalu kembali ke layar login.

### Daftar kode error
| error_code | HTTP | Pesan bawaan |
|---|---|---|
"""


def build_description() -> str:
    rows = "\n".join(
        f"| `{code}` | {status} | {message} |"
        for code, (status, message) in ERROR_CATALOG.items()
    )
    return _INTRO + rows + "\n"
