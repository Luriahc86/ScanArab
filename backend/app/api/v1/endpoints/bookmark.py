# Fitur bookmark / simpan kata BELUM dibuat karena perilakunya belum diputuskan.
#
# [FE] Tolong pastikan: tombol "Simpan" di layar Hasil Scan maksudnya apa?
#      a) Simpan ke riwayat  -> tidak perlu endpoint baru; /recognize sudah otomatis
#                               menyimpan ke riwayat (lihat data.scan_id).
#      b) Tandai sebagai kata favorit -> backend perlu tabel dan endpoint baru di file ini.
#
# [NEXT] Kalau jawabannya (b), rencana kontraknya:
#        POST   /bookmarks            body {"word_id": 1}       -> 201, 409 kalau sudah ada
#        GET    /bookmarks?page=&limit=                         -> daftar kata favorit
#        DELETE /bookmarks/{word_id}                            -> hapus dari favorit
#        Tabel: bookmarks(id, user_id -> users.id, word_id -> vocab_cache.word_id,
#        created_at, UNIQUE(user_id, word_id)). Khusus user login, bukan tamu.
#        Setelah dibuat, daftarkan router-nya di app/api/v1/api.py.
