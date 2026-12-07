# VEYRON Game Files Hosting

File di folder ini adalah manifest yang harus diupload ke root website
`https://veyron-samp.com/` agar aplikasi bisa mengunduh game files GTA:SA
dan SA-MP saat pertama dibuka user.

## Cara kerja

1. App mengambil `https://veyron-samp.com/update.json` saat splash screen.
2. `update.json` menunjuk ke file-list JSON (mis. `game-files-standard.json`).
3. App membandingkan tiap file di list dengan file lokal di
   `/sdcard/Android/data/com.veyron.multiplayer/files/` — yang belum ada
   atau ukurannya beda didownload paralel (4 thread, dengan resume).

## Format file-list JSON

```json
{
  "files": [
    {
      "name": "texdb.img",
      "path": "texdb.img",
      "size": 123456789,
      "url": "https://veyron-samp.com/gamedata/texdb.img",
      "gpu": "all"
    }
  ]
}
```

- `path` : lokasi file relatif di folder game (`Android/data/.../files/`)
- `size` : ukuran file dalam bytes (harus akurat — dipakai untuk cek update)
- `url`  : direct download URL file tsb (harus bisa di-download langsung,
           bukan halaman viewer)
- `gpu`  : `all`, `dxt`, `pvr`, atau `etc` — file hanya didownload jika
           cocok dengan GPU device (kosongkan/`all` untuk semua device)

## Generate manifest otomatis

Jalankan script ini di folder berisi file game (struktur folder sama
dengan `path` di manifest):

```
python generate_manifest.py <folder-game> https://veyron-samp.com/gamedata > game-files-standard.json
```

Lalu upload:
- `update.json` -> root veyron-samp.com
- `game-files-*.json` -> root veyron-samp.com
- folder `gamedata/` -> veyron-samp.com/gamedata/ (isi: file game mentah)

## Catatan

- `game_version` di update.json saat ini tidak dipakai untuk memaksa
  update APK (fitur update APK dinonaktifkan). Biarkan "1.0.0".
- Kalau `samp_list_url` diisi, file SA-MP tambahan ikut dicek.
- Modpack di tab Files memakai `app/src/main/assets/launcher/modpacks.json`
  — beda sistem, lihat komentar di file tsb.
