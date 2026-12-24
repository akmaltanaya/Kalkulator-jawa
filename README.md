# Kalkulator Jawa — Android APK

Aplikasi Android native untuk menghitung **hari** dan **pasaran Jawa** dari tanggal Masehi.
Rumus diambil langsung dari situs referensi (`https://caripasaranbytnynbl.netlify.app/`), lalu
dikemas ulang dengan tampilan yang lebih minimalis dan modern.

## Rumus (sama persis dengan situs referensi)

```
BL = bulan, TH = tahun
jika bulan Januari (1) atau Februari (2):  BL = bulan + 12, TH = tahun - 1

A  = int(TH / 100)
AK = int(A / 4)
B  = 2 + AK - A
Ac = int(365.25 × TH)
Bc = int(30.6001 × (BL + 1))
JD = 1720994.5 + Ac + Bc + TG + B
JDI = int(JD)

MH = frac((JDI + 2) / 7)      → HR = round(MH × 7 + 1)  (jika >7 kurangi 7, 0→7)
MP = frac((JDI + 2) / 5)      → PS = round(MP × 5)      (0 = Kliwon / ke-5)

Hari    : 1 Ahad, 2 Senin, 3 Selasa, 4 Rabu, 5 Kamis, 6 Jumat, 7 Sabtu
Pasaran : 1 Legi, 2 Pahing, 3 Pon, 4 Wage, 5 Kliwon
```

Sudah diuji: 0 selisih hari terhadap kalender Gregorian untuk seluruh tanggal 1900–2100,
dan pasaran berurutan konsisten (Legi → Pahing → Pon → Wage → Kliwon).
Contoh: 17 Agustus 1945 = **Jumat Legi** (JDI 2.431.684).

## Fitur

- Input tanggal / bulan / tahun dengan validasi tanggal (termasuk tahun kabisat)
- Tombol **Hari Ini** dan **Kalender** (pilih tanggal langsung, geser bulan/tahun)
- Hasil besar & jelas: angka hari, nama hari, angka pasaran, nama pasaran + gabungan
- **Detail perhitungan** bertahap (TG, BL, TH, A, AK, B, Ac, Bc, JD, JDI, MH, HR, MP, PS)
- Warna aksen berbeda untuk tiap pasaran (Legi, Pahing, Pon, Wage, Kliwon)
- 100% offline, tanpa iklan, tanpa izin khusus, ukuran APK ± 68 KB

## Tampilan

Tema terang minimalis: latar `#F7F6F2`, kartu putih membulat, tipografi sans-serif,
tombol utama gelap, aksen emas/amber. Ikon launcher bulan sabit & bintang emas di atas
latar gelap (adaptive icon untuk Android 8+).

## Struktur proyek

```
app/src/main/
  AndroidManifest.xml
  java/com/kalkulatorjawa/app/MainActivity.java   ← rumus + UI logic
  res/layout/activity_main.xml
  res/layout/item_detail_row.xml
  res/drawable/…                                   ← shape & ripple
  res/values/…                                     ← warna, teks, tema
  res/mipmap-*/…                                   ← ikon launcher
tools/
  make-icons.js                                    ← generator ikon PNG (Node.js)
  build.sh                                         ← build APK tanpa Gradle
dist/
  KalkulatorJawa-v1.0.apk                          ← APK siap pasang
```

## Build ulang

Prasyarat: JDK 17 (`javac`), Android SDK build-tools 34.0.0 + platform android-34,
`zip`, Node.js (opsional, hanya untuk membuat ulang ikon).

```bash
# opsional: buat ulang ikon
node tools/make-icons.js

# build APK (aapt2 → javac → d8 → zipalign → apksigner)
ANDROID_HOME=/opt/android-sdk bash tools/build.sh
```

Keystore debug dibuat otomatis di `keystore/release.keystore`
(password: `kalkulatorjawa`, alias: `kalkulatorjawa`) bila belum ada.

## Instalasi ke HP

1. Salin `dist/KalkulatorJawa-v1.0.apk` ke perangkat Android.
2. Buka file APK → izinkan **Instal aplikasi tidak dikenal** bila diminta.
3. Selesai — aplikasi **Kalkulator Jawa** siap dipakai secara offline.

Minimal Android 5.0 (API 21), target Android 14 (API 34).
