# P8 Fitur Khusus Platform

Tema 20: Resep Masakan Anak Kos

## Anggota Kelompok 6

| Nama | NIM | Bagian |
| :- | :- | :- |
| Hanung Akbar Pramusintho | 124140207 | |
| Rajendra Rifandy | 124140099 | |
| Firman Luthfiansyah | 124140044 | |

## Cara menjalankan

```
./gradlew :server:run
./gradlew :app:desktopApp:run
```

## Fitur platform

| Fitur | Android | Desktop |
| :- | :- | :- |
| `getar()` | Getar 200 ms lewat `Vibrator` | Bunyi beep |
| `TombolFoto` | Minta izin kamera lalu buka kamera | Tombol nonaktif "Kamera tidak tersedia di desktop" |

`Pemberitahu` adalah interface di commonMain. Setelah resep tersimpan, form memanggil `pemberitahu.beritahu(...)`. Versi asli `PemberitahuGetar` memanggil `getar()`, versi palsu `PemberitahuPalsu` hanya mencatat pesan untuk test.

## Tabel pola izin kamera

| Pertanyaan | Jawaban |
| :- | :- |
| Diminta kapan | Saat tombol "Foto masakan" ditekan, bukan saat aplikasi dibuka |
| Kalau ditolak sekali | Muncul "Izin kamera dibutuhkan untuk memotret masakan.", tombol bisa ditekan lagi |
| Kalau ditolak dua kali | Muncul tombol Buka Pengaturan |
| Di desktop | Tidak ada izin, tombol nonaktif |
| Versi palsu | `PemberitahuPalsu` untuk getar |

## Isi

| Berkas | Isi |
| :- | :- |
| `platform/FiturPlatform.kt` | `expect fun getar()`, `expect fun TombolFoto`, `Pemberitahu`, versi asli dan palsu |
| `platform/FiturPlatform.android.kt` | Getar, izin kamera, `TakePicturePreview`, tombol Buka Pengaturan |
| `platform/FiturPlatform.jvm.kt` | Beep dan tombol kamera nonaktif |
| `ui/FormResepScreen.kt` | Tombol foto, pratinjau foto, dan pemberitahuan setelah tersimpan |
| `AndroidManifest.xml` | Izin `CAMERA` dan `VIBRATE`, kamera tidak wajib ada |

## Checkpoint minggu 8

| No | Yang diselesaikan | Letak |
| :- | :- | :- |
| 1 | Fitur getar dengan expect/actual dan versi palsu | `platform/` |
| 2 | Izin kamera dan foto masakan di form | `TombolFoto`, `FormResepScreen` |
| 3 | Tabel pola izin | README ini |

## Test

`./gradlew :app:shared:jvmTest :server:test`: 16 test aplikasi dan 5 test server lulus.
