# P9 Integrasi AI dengan Gemini

Tema 20: Resep Masakan Anak Kos

## Anggota Kelompok 6

| Nama | NIM | Bagian |
| :- | :- | :- |
| Hanung Akbar Pramusintho | 124140207 | |
| Rajendra Rifandy | 124140099 | |
| Firman Luthfiansyah | 124140044 | |

## Cara menjalankan

Tulis kunci Gemini di `local.properties` (berkas ini tidak ikut ke git):

```
GEMINI_API_KEY=isi_kunci_di_sini
```

```
./gradlew :server:run
./gradlew :app:desktopApp:run
```

Task `buatKunciRahasia` membaca kunci itu lalu membuat `KunciRahasia.kt` di folder build. Kalau kunci kosong, aplikasi memakai `AsistenPalsu` jadi tetap bisa dicoba tanpa internet.

## Fitur asisten

Pengguna menulis bahan yang tersisa dan budget, lalu asisten menyarankan satu resep lengkap dengan bahan, langkah, perkiraan biaya, dan lama masak. Gemini diminta menjawab dalam JSON sesuai skema `SaranResep`, jadi jawabannya langsung bisa dibaca aplikasi.

## Data yang tidak boleh dikirim ke AI

| Data | Alasan |
| :- | :- |
| Nama, NIM, alamat kos | Data pribadi |
| Foto masakan | Tidak dibutuhkan untuk saran resep |
| Isi database resep pengguna | Cukup bahan yang diketik saja |
| Kunci API di dalam prompt | Kunci hanya dikirim lewat header |

## Isi

| Berkas | Isi |
| :- | :- |
| `ai/GeminiDto.kt` | Bentuk permintaan, respons, dan skema JSON |
| `ai/Prompt.kt` | `susunPromptResep`, bahan dibungkus tag `<bahan>` |
| `ai/Asisten.kt` | `AsistenResep`, `AsistenGemini`, `AsistenPalsu`, `AsistenGagal` |
| `ui/AsistenViewModel.kt` | State Kosong, Memuat, Saran, Gagal |
| `ui/LayarAsisten.kt` | Kolom bahan dan budget, tombol Minta saran, kartu saran |

## Checkpoint minggu 9

| No | Yang diselesaikan | Letak |
| :- | :- | :- |
| 1 | Kunci API aman di `local.properties` | `app/shared/build.gradle.kts` |
| 2 | Prompt terstruktur dan jawaban JSON | `ai/Prompt.kt`, `ai/GeminiDto.kt` |
| 3 | Layar asisten dengan state memuat dan gagal | `ui/LayarAsisten.kt` |
| 4 | Versi palsu untuk test | `AsistenPalsu`, `AsistenGagal` |

## Test

`./gradlew :app:shared:jvmTest :server:test`: 22 test aplikasi dan 5 test server lulus.
