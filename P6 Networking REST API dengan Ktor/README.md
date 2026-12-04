# P6 — Networking REST API dengan Ktor

Nama Kelompok:

- Hanung Akbar Pramusintho (124140207)
- Rajendra Rifandy (124140099)
- Firman Luthfiansyah (124140044)

## Alamat API

Server Ktor berjalan di port `8080`.

| Konteks | Base URL |
|---|---|
| Desktop / host | `http://localhost:8080` |
| Android emulator | `http://10.0.2.2:8080` |
| HP fisik (satu Wi-Fi) | `http://192.168.1.4:8080` |

Jalankan server:

```bash
./gradlew :server:run
```

## Endpoint

| Method | Path | Fungsi |
|---|---|---|
| GET | `/` | Health check |
| GET | `/api/resep` | Daftar semua resep |
| GET | `/api/resep/{id}` | Detail satu resep |
| POST | `/api/resep` | Tambah resep |
| PUT | `/api/resep/{id}/status` | Ubah status resep |
| DELETE | `/api/resep/{id}` | Hapus resep |

Contoh:

```bash
curl http://localhost:8080/api/resep
curl http://localhost:8080/api/resep/1

curl -X POST http://localhost:8080/api/resep \
  -H "Content-Type: application/json" \
  -d '{"nama":"Indomie Telur","deskripsi":"Cepat","alatMasak":"Panci","kategori":"Hemat Banget"}'

curl -X PUT http://localhost:8080/api/resep/1/status \
  -H "Content-Type: application/json" \
  -d '"Disetujui"'

curl -X DELETE http://localhost:8080/api/resep/1
```

Status valid: `Diajukan`, `Disetujui`, `Ditolak`.

## Test

```bash
./gradlew :server:test
```
