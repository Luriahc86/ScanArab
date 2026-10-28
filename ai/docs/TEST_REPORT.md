# Laporan Pengujian AI — ScanArab

Tanggal pembaruan: 24 Oktober 2026
Branch kerja: `deploy`

Dokumen ini membedakan pengujian unit/mock, benchmark lokal, evaluasi kualitas, dan
uji integrasi nyata. Nilai semantic quality hanya diklaim bila ada review manusia.

## Ringkasan

| Area | Status | Bukti utama |
|---|---|---|
| QARI-OCR persistent service | Lulus lokal | `/ready` membalas `ready`; model dimuat di `llama-server` terpisah. |
| Evaluasi QARI 1–3 kata | Selesai baseline | 49/50 request berhasil; CER 20.77%, WER 44.66%, exact match 38.78%. |
| NLLB persistent CPU service | Lulus lokal | `/ready` membalas model `local` sudah dimuat pada CPU. |
| NLLB latency benchmark | Selesai | Warm request rata-rata 0.3098 detik pada 10 sampel. |
| NLLB evaluasi 50 kosakata | Selesai metrik otomatis | Plain normalized exact match 60%; diakritik 54%; semantic review belum selesai. |
| NLLB decoding experiment | Selesai | Greedy tetap kandidat terbaik berdasarkan normalized match dan latency. |
| NLLB context experiment | Selesai terbatas | Context meningkatkan normalized match pada sebagian kasus; tidak cukup untuk integrasi otomatis. |
| Backend orchestration test | Lulus | 22 mocked backend tests passed. |
| End-to-end nyata | Lulus lokal | Gambar melewati backend → QARI → NLLB pada request cache miss. |

## 1. QARI-OCR

### Service dan readiness

- Endpoint: `POST /recognize`.
- Input: `multipart/form-data`, field `image`.
- Respons aktual: `word`, `harakat`, `confidence`, `latency_sec`.
- Model berjalan persistent melalui `llama-server`; FastAPI tidak memuat ulang GGUF setiap request.
- Hardware lokal yang tercatat: NVIDIA GeForce RTX 3050 Laptop GPU, VRAM 4 GB.

### Evaluasi CER/WER

Evaluasi memakai 50 sampel validation deterministic dari dataset Arabic OCR printed,
dibatasi 1–3 kata. Aturan metrik: Unicode NFC, whitespace dinormalisasi, tanpa menghapus
huruf atau tanda baca untuk metrik utama.

| Metrik | Hasil |
|---|---:|
| Total sampel | 50 |
| Request berhasil | 49 |
| Request gagal | 1 |
| Corpus CER | 20.77% |
| Corpus WER | 44.66% |
| Exact match accuracy | 38.78% dari request berhasil |
| Rata-rata latency | 5.14 detik |
| Median latency | 5.04 detik |

Hasil ini adalah baseline lokal ScanArab, bukan klaim memenuhi target playbook. Model masih
lemah pada frasa panjang, angka yang menempel pada kata, serta sebagian tanda baca.

### Perbandingan preprocessing terpisah

Eksperimen berikut adalah run pembanding terpisah pada scope Arab 1–3 kata; hasilnya tidak
boleh dicampur atau dirata-ratakan dengan tabel baseline di atas.

| Konfigurasi | Request berhasil | CER | WER | Exact match | Keputusan |
|---|---:|---:|---:|---:|---|
| Baseline | 50/50 | 17.41% | 44.44% | 34% | Dipertahankan |
| Autocontrast | 50/50 | 17.52% | 45.19% | 36% | Tidak dipakai |
| Contrast 1.3 | 50/50 | 20.57% | 50.37% | 30% | Tidak dipakai |

### Percobaan tashkīl penuh untuk field `harakat`

Pada 24 Oktober 2026, prompt QARI diperjelas agar `word` tetap tanpa harakat dan `harakat`
berisi vokalisasi Arab terbaik meski gambar sumber gundul. Jika huruf dasar hasil vokalisasi
berbeda dari `word`, service memakai teks `word` sebagai fallback dan menandai
`harakat_status: fallback_unvocalized`. Ini mencegah dua field yang sebenarnya memuat kata
berbeda dikirim sebagai satu pasangan.

Run kontrol pada 50 gambar yang sama:

| Metrik | Prompt lama (salin tanda yang tampak) | Prompt tashkīl penuh |
|---|---:|---:|
| OCR sukses | 48/50 | 48/50 |
| `harakat` dengan tanda diakritik | 3/48 | 16/48 |
| Pasangan translasi plain/harakat lengkap | 46 | 48 |
| Pasangan dengan output NLLB berbeda | 9 | 13 |

Pada run prompt tashkīl penuh, rata-rata latency inference QARI 1.5581 detik; NLLB plain
0.6632 detik dan NLLB harakat 0.6619 detik. Dua gambar mendapat HTTP 502 dengan pesan
respons model tidak dapat diproses. Keluaran NLLB berbeda hanya menunjukkan input marks
mengubah prediksi, bukan membuktikan terjemahan lebih akurat. Dataset tidak memiliki referensi
Indonesia dan belum ada semantic review. Setelah perubahan, test unit QARI lulus **22 passed**
dan test backend lulus **23 passed**.

Hasil per gambar tersimpan lokal dan di-ignore Git di
`ai/qari_ocr/evaluation/artifacts/paired_diacritics_50/results_prompt_vocalized_fallback/`.
Laporan rinci run ada pada `image_diacritics_report.md` di folder tersebut.

Aturan pemilihan: kandidat hanya menggantikan baseline bila CER dan WER keduanya lebih
rendah pada data dan normalisasi yang sama. Exact match dan latency hanya menjadi tie-breaker.

## 2. NLLB-200 Arabic → Indonesian

### Persistent local CPU benchmark

Model: `facebook/nllb-200-distilled-600M`, CPU, greedy decoding, `max_new_tokens=32`.

| Metrik | Hasil |
|---|---:|
| Startup service/model | 4.2159 detik |
| Request pertama | 0.5300 detik |
| Warm request rata-rata | 0.3098 detik |
| Warm request median | 0.3175 detik |
| Warm request minimum–maksimum | 0.2584–0.3918 detik |
| Perkiraan process RSS | 2.91 GB |

### Evaluasi 50 kosakata

Raw exact match dan normalized exact match dipisahkan. Normalisasi vocabulary memakai
Unicode NFC, `casefold`, normalisasi whitespace, dan pembersihan tanda baca terminal.
Normalized match bukan semantic accuracy.

| Varian | Raw exact match | Normalized exact match | Rata-rata HTTP latency | Semantic review coverage |
|---|---:|---:|---:|---:|
| Plain Arabic | 0/50 | 30/50 (60%) | 0.3859 detik | 0% |
| Arabic berharakat | 0/50 | 27/50 (54%) | 0.3908 detik | 0% |

Label manual tersedia: `correct`, `acceptable_alternative`, `partially_correct`,
`incorrect`, dan `needs_review`. Semua hasil yang belum direview dikeluarkan dari semantic
accuracy; tidak ada semantic accuracy final yang diklaim.

### Uji berpasangan dari keluaran OCR gambar

Pada 24 Oktober 2026, 50 gambar validation (seed 42, 1–3 kata) masing-masing dikirim sekali ke
QARI. Hasil `word` dan `harakat` dari gambar yang sama kemudian diterjemahkan terpisah melalui
NLLB lokal CPU, dengan decoding greedy yang sama.

| Hasil | Nilai |
|---|---:|
| OCR sukses / gagal | 48 / 2 (dua respons HTTP 502) |
| Respons OCR sukses tetapi teks kosong | 2 |
| Pasangan translasi lengkap | 46 |
| Output translasi sama setelah normalisasi tampilan | 37/46 |
| Output translasi berbeda | 9/46 |
| Keluaran `harakat` yang memiliki tanda diakritik Unicode | 3/48 |
| Pasangan bertanda diakritik yang outputnya berubah | 3/3 |
| Rata-rata latency inference NLLB: plain / harakat | 0.7590 / 0.8064 detik |

Dataset OCR ini tidak menyediakan referensi Bahasa Indonesia, sehingga test ini tidak memberi
skor akurasi terjemahan. Tiga pasangan bertanda diakritik terlalu sedikit untuk menyimpulkan
bahwa harakat meningkatkan atau menurunkan akurasi. Sembilan output berbeda hanya menunjukkan
teks prediksi berubah, bukan varian mana yang benar. Hasil per gambar dan placeholder review
tersimpan lokal pada `ai/qari_ocr/evaluation/artifacts/paired_diacritics_50/results/`.
Script yang dapat dipakai ulang adalah `ai/nllb_translation/evaluation/evaluate_qari_image_diacritics.py`.

### Decoding: greedy vs beam

| Input | Greedy | Beam 2 | Beam 4 | Keputusan |
|---|---:|---:|---:|---|
| Plain | 60%, 0.3778 dtk | 56%, 0.5656 dtk | 58%, 0.6172 dtk | Greedy |
| Berharakat | 54%, 0.4009 dtk | 46%, 0.5863 dtk | 46%, 0.6385 dtk | Greedy |

Angka adalah normalized exact match dan rata-rata latency internal. Beam search menambah
latency tanpa meningkatkan hasil agregat; konfigurasi produksi greedy dipertahankan.

### Context sensitivity

Tujuh kosakata ambigu diuji dalam bentuk standalone dan frasa Arab natural.

| Varian | Standalone normalized match | Context normalized match | Rata-rata latency standalone → context |
|---|---:|---:|---:|
| Plain | 1/7 (14.29%) | 3/7 (42.86%) | 0.3781 → 0.4877 dtk |
| Berharakat | 2/7 (28.57%) | 3/7 (42.86%) | 0.3750 → 0.4757 dtk |

Dari 14 perbandingan: context mengubah hasil menjadi normalized match pada 5 kasus,
menurunkan normalized match pada 2 kasus, keduanya match pada 1 kasus, dan keduanya tidak
match pada 6 kasus. Karena review manusia belum ada, context tidak dipakai otomatis pada
OCR output produksi.

## 3. Backend orchestration

Backend mempertahankan endpoint Android yang ada: `POST /api/v1/recognize`.

- QARI dipanggil dengan HTTP multipart ke `POST /recognize`.
- NLLB dipanggil dengan JSON ke `POST /translate` menggunakan hasil QARI `word`.
- `harakat` dipertahankan terpisah untuk tampilan Android.
- `meta.latency` memisahkan backend processing, OCR/NLLB HTTP round-trip, dan latency internal yang dilaporkan model.
- Jika OCR berhasil namun NLLB gagal, backend membalas HTTP `207 partial_success` dengan OCR asli dan status translation eksplisit.

### Mocked tests

Perintah yang dijalankan:

```powershell
cd backend
.\.venv\Scripts\python.exe -m pytest tests -q
```

Hasil: **22 passed**. Cakupan mencakup sukses QARI → NLLB, validasi gambar, OCR kosong,
OCR timeout/unavailable, serta translation timeout/unavailable/invalid response. Test ini
memakai mock dan tidak memuat model.

### Real end-to-end test

Readiness yang berhasil diverifikasi:

```text
QARI      http://127.0.0.1:8000/ready      -> ready
NLLB      http://127.0.0.1:8002/ready      -> ready, local model loaded on CPU
Backend   http://127.0.0.1:8001/api/v1/health -> healthy
```

1. `011.jpg` menghasilkan `باب` → `Pintu`, confidence 0.99. Ini adalah cache hit,
   sehingga tidak mengukur request NLLB.
2. `051.jpg` menghasilkan `شباب`, `source_cached: false`, dan `translation_status: translated`.
   Field NLLB HTTP/inference latency terisi, sehingga ini membuktikan request cache-miss
   melewati backend → QARI → NLLB.

Untuk request `051.jpg`, total latency sekitar 4.64 detik; backend processing sekitar
0.008 detik; OCR HTTP sekitar 1.47 detik; dan NLLB HTTP sekitar 3.16 detik. Terjemahan
yang dihasilkan adalah `Dia`, yang tidak tepat untuk `شباب` dalam konteks umum. Ini adalah
keterbatasan kualitas terjemahan, bukan kegagalan integrasi teknis.

### Temuan operasional: OCR service tidak aktif

Pada 19 Oktober 2026, backend menerima request tetapi membalas `503 OCR_UNAVAILABLE` dengan
log `ConnectError`. Pemeriksaan menunjukkan `QARI_OCR_URL` sudah menunjuk ke
`http://127.0.0.1:8000`, tetapi QARI `GET /ready` dan llama-server `GET /v1/models` sama-sama
tidak dapat dihubungi. Penyebabnya adalah proses QARI API dan llama-server sedang mati, bukan
bug endpoint backend. Solusi: jalankan `scripts/start_model_server.ps1`, lalu
`scripts/start_api.ps1`, dan verifikasi kedua endpoint sebelum menguji backend. Pada RTX 3050
4 GB, gunakan `QARI_GPU_LAYERS=8`; nilai 99 dapat gagal karena VRAM tidak mencukupi.

## Kesimpulan

Integrasi lokal sudah dibuktikan dengan request nyata dan metrik latency per tahap. QARI dan
NLLB tidak digabung ke satu proses serta tetap persistent. Kualitas OCR dan terutama
terjemahan belum cukup untuk dianggap final tanpa review manusia dan pengujian robustness.
