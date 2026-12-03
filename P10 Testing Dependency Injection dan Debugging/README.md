# P10 Testing, Dependency Injection, dan Debugging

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
./gradlew :app:shared:jvmTest :server:test
```

## Dependency Injection dengan Koin

Sebelumnya semua objek dibuat manual di `App` pakai `remember`. Sekarang semuanya didaftarkan di `di/ModulAplikasi.kt`.

| Modul | Isi |
| :- | :- |
| `dataModule(pabrik)` | Database, HttpClient, `SumberResep`, `RepositoriResep`, `DrafResep`, `AsistenResep`, `Pemberitahu` |
| `uiModule` | `DaftarViewModel`, `FormResepViewModel`, `AsistenViewModel`, dan `DetailViewModel` yang menerima id lewat `parametersOf` |

`App` membungkus layar dengan `KoinApplication`, lalu tiap layar mengambil ViewModel pakai `koinViewModel()`.

## Test

| Berkas | Yang dites |
| :- | :- |
| `ModulAplikasiTest` | Semua objek Koin bisa dibuat, modul uji bisa mengganti versi asli, ViewModel daftar dan detail jalan dengan sumber palsu |
| `AsistenTest` | Prompt, skema JSON, dan state asisten |
| `PenyimpananLokalTest` | Database lokal dan mode offline |
| `LayarResepTest` | Logika form dan format |
| `FiturPlatformTest` | Pemberitahu palsu |

Hasil: 27 test aplikasi dan 5 test server lulus.

## Catatan debugging

| Masalah | Penyebab | Perbaikan |
| :- | :- | :- |
| Build gagal `Incorrect syntax for -Xfragment-sources` | Nama folder awalnya memakai koma, compiler Kotlin memotong path di koma | Nama folder diganti tanpa koma |

Hal yang dijaga supaya tidak jadi bug:

- ViewModel detail diberi `key = "detail-$id"` supaya tiap resep punya ViewModel sendiri.
- Test ViewModel menunggu pakai `uiState.first { ... }` karena `stateIn` baru jalan saat ada yang mengamati.

## Checkpoint minggu 10

| No | Yang diselesaikan | Letak |
| :- | :- | :- |
| 1 | Koin untuk semua objek dan ViewModel | `di/ModulAplikasi.kt`, `App.kt` |
| 2 | Test modul Koin dengan versi palsu | `ModulAplikasiTest` |
| 3 | Catatan debugging | README ini |
