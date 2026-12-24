# Kalkulator Jawa — Hitung Hari & Pasaran

Aplikasi Android native untuk menghitung **hari** dan **pasaran Jawa** dari tanggal Masehi,
lengkap dengan alur perhitungannya.

Rumus diambil dari kitab **Inkasyaf al-Hisab** karya **Gus Faizin** (Ponpes Darussaadah),
sumber yang sama dengan situs [caripasaranbytnynbl.netlify.app](https://caripasaranbytnynbl.netlify.app/).

> Versi web bisa langsung dibuka di: **https://caripasaranbytnynbl.netlify.app/**
>
> Repo versi web sebelumnya: [akmalnabill/Hitung_pasaran](https://github.com/akmalnabill/Hitung_pasaran)

---

## 🎯 Tujuan

- Memudahkan untuk menghitung atau mencari hari pasaran dengan cepat dan lengkap
- Mengetahui alur perhitungannya, karena disertai rumus lengkap di dalam aplikasi

## ✨ Fitur

| Fitur | Keterangan |
|---|---|
| 🧮 Rumus lengkap | Julian Day Number (JD → JDI → MH/HR → MP/PS) |
| 📅 Input fleksibel | Tanggal, bulan, tahun + validasi (termasuk tahun kabisat) |
| ⚡ Hari Ini | Isi otomatis dengan tanggal hari ini |
| 🗓 Kalender | Pilih tanggal langsung dari kalender interaktif |
| 🔍 Detail perhitungan | Tampilkan semua langkah: TG, BL, TH, A, AK, B, Ac, Bc, JD, JDI, MH, HR, MP, PS |
| 🎨 Warna pasaran | Setiap pasaran punya warna aksen sendiri |
| 📴 Offline | Tanpa internet, tanpa iklan, tanpa izin khusus |
| 🪶 Ringan | APK ± 67 KB, minimal Android 5.0 (API 21), target Android 14 (API 34) |

---

## 📱 Cara Pakai

1. Unduh APK dari halaman [**Releases**](https://github.com/akmaltanaya/Kalkulator-jawa/releases/latest)
   → file `KalkulatorJawa-v1.0.apk`
2. Buka file APK di HP → izinkan **Instal aplikasi tidak dikenal** bila diminta
3. Buka aplikasi **Kalkulator Jawa**
4. Isi tanggal, bulan, dan tahun yang dicari (atau tekan **Hari Ini** / **Kalender**)
5. Tekan tombol **Hitung Hari & Pasaran**
6. Tekan **Lihat detail perhitungan** untuk melihat alur rumusnya

### Tangkapan Layar

| Input | Kalender | Hasil | Detail Perhitungan |
|---|---|---|---|
| ![Input](docs/screenshot-input.jpg) | ![Kalender](docs/screenshot-kalender.jpg) | ![Hasil](docs/screenshot-hasil.jpg) | ![Detail](docs/screenshot-detail.jpg) |

Contoh: **17 Agustus 1945 → Jumat Legi** (JDI 2.431.684)

---

## 🧮 Dasar Rumus

Rumus dari kitab *Inkasyaf al-Hisab* (Gus Faizin, Ponpes Darussaadah):

![Rumus Kitab](docs/rumus-kitab.jpg)

```
Jika bulan = 1 atau 2 (Januari/Februari):
    BL = bulan + 12
    TH = tahun - 1
Selain itu: BL = bulan, TH = tahun

TG = tanggal
A  = int(TH / 100)
AK = int(A / 4)
B  = 2 + AK - A
Ac = int(365.25 × TH)
Bc = int(30.6001 × (BL + 1))
JD = 1720994.5 + Ac + Bc + TG + B
JDI = int(JD)

MH = frac((JDI + 2) / 7)   →  HR = round(MH × 7 + 1)   (jika >7 dikurangi 7, 0 → 7)
MP = frac((JDI + 2) / 5)   →  PS = round(MP × 5)       (0 = Kliwon / ke-5)
```

**Tabel hasil:**

| Kode | Arti | Nilai |
|---|---|---|
| HR | Hari | 1 Ahad · 2 Senin · 3 Selasa · 4 Rabu · 5 Kamis · 6 Jumat · 7 Sabtu |
| PS | Pasaran | 1 Legi · 2 Pahing · 3 Pon · 4 Wage · 5 Kliwon |

**Contoh perhitungan — 15 April 2026:**

| Kode | Uraian | Nilai |
|---|---|---|
| TG | Tanggal Hisab | 15 |
| BL | Bulan Hisab | 4 |
| TH | Tahun Hisab | 2026 |
| A | int(TH / 100) | 20 |
| AK | int(A / 4) | 5 |
| B | 2 + AK − A | −13 |
| Ac | int(365.25 × TH) | 739.996 |
| Bc | int(30.6001 × (BL + 1)) | 153 |
| JD | 1720994.5 + Ac + Bc + TG + B | 2.461.145,5 |
| JDI | int(JD) | 2.461.145 |
| MH | frac((JDI + 2) / 7) | 0,4286 |
| HR | round(MH × 7 + 1) | **4 = Rabu** |
| MP | frac((JDI + 2) / 5) | 0,4000 |
| PS | round(MP × 5) | **2 = Pahing** |

Hasil: **Rabu Pahing** ✅

---

## 🛠 Struktur Proyek

```
app/src/main/
├── AndroidManifest.xml
├── java/com/kalkulatorjawa/app/MainActivity.java   ← rumus + logika UI
└── res/
    ├── layout/activity_main.xml                    ← tampilan utama
    ├── layout/item_detail_row.xml                  ← baris tabel detail
    ├── drawable/                                   ← shape & ripple
    ├── values/                                     ← warna, teks, tema
    └── mipmap-*/                                   ← ikon launcher
tools/
├── build.sh                                        ← build APK tanpa Gradle
└── make-icons.js                                   ← generator ikon (Node.js)
docs/                                               ← gambar untuk README
dist/
└── KalkulatorJawa-v1.0.apk                         ← APK siap pasang
```

---

## 🔨 Build Sendiri

**Prasyarat:** JDK 17 (`javac`), Android SDK `build-tools;34.0.0` + `platforms;android-34`,
`zip`, dan Node.js (opsional untuk membuat ulang ikon).

```bash
# opsional: buat ulang ikon launcher
node tools/make-icons.js

# build APK: aapt2 → javac → d8 → zipalign → apksigner
ANDROID_HOME=/opt/android-sdk bash tools/build.sh
# hasil → dist/KalkulatorJawa-v1.0.apk
```

Keystore debug dibuat otomatis di `keystore/release.keystore`
(password `kalkulatorjawa`, alias `kalkulatorjawa`) bila belum ada.

---

## 🐞 Laporan Bug

Selama pemakaian belum ditemukan error. Kalau kamu menemukan bug atau punya saran,
silakan buat [**Issue**](https://github.com/akmaltanaya/Kalkulator-jawa/issues) atau
kirim pesan lewat GitHub.

---

By: **Akmal** — [ponpes darul ulum]
