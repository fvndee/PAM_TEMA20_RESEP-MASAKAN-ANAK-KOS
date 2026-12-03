# P7 Penyimpanan Lokal dan Offline-first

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

Database desktop disimpan di `~/.resep-anak-kos/resep.db`. Di Android namanya `resep.db`.

## Data apa disimpan di mana

| Data | Tempat | Alasan |
| :- | :- | :- |
| Daftar resep | Database SQLDelight | Banyak baris dan perlu tetap tampil tanpa internet |
| Draf form resep | Database SQLDelight, tabel satu baris | Isian tidak hilang saat aplikasi ditutup |
| Foto resep | Berkas, database cukup simpan alamatnya | Ukurannya besar |

## Isi

| Berkas | Isi |
| :- | :- |
| `sqldelight/.../Resep.sq` | Tabel `ResepEntity` dan query `semua`, `byId`, `simpan`, `ubahStatus`, `hapusSemua` |
| `sqldelight/.../Draf.sq` | Tabel `DrafEntity` yang hanya boleh punya satu baris (`id = 1`) |
| `data/lokal/DriverFactory.kt` | `expect class DriverFactory`, actual di Android dan desktop |
| `data/lokal/PemetaanLokal.kt` | DTO ke entity, entity ke `Resep` |
| `data/lokal/DrafResep.kt` | Simpan, ambil, dan hapus draf form |
| `data/RepositoriResep.kt` | Layar membaca dari database. `segarkan()` ambil dari server dulu, baru ganti isi database dalam satu transaction |
| `ui/DaftarViewModel.kt` | Kalau server mati, data lama tetap tampil dengan pesan merah kecil |
| `ui/FormResepViewModel.kt` | Setiap ketikan disimpan ke draf, draf dihapus setelah resep terkirim atau tombol Kosongkan ditekan |

## Checkpoint minggu 7

| No | Yang diselesaikan | Letak |
| :- | :- | :- |
| 1 | Database resep dengan SQLDelight di Android dan desktop | `Resep.sq`, `DriverFactory` |
| 2 | Daftar resep tetap tampil saat server mati | `RepositoriResep`, `DaftarViewModel` |
| 3 | Draf form tersimpan otomatis | `Draf.sq`, `DrafResep` |

## Cara uji mode offline

1. Jalankan server dan aplikasi, daftar resep tampil.
2. Matikan server, tutup aplikasi, lalu buka lagi.
3. Daftar resep tetap tampil dengan pesan "Tidak bisa terhubung ke server".

## Test

`./gradlew :app:shared:jvmTest :server:test`: 14 test aplikasi dan 5 test server lulus. `PenyimpananLokalTest` memakai database di memori dan sumber data palsu.
