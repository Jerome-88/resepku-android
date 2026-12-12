# ResepKu

Aplikasi Android (Java) untuk menyimpan resep makanan. Ketuk foto makanan
untuk melihat resepnya, atau tambahkan foto dan resep buatan sendiri. Semua
data disimpan secara lokal di SQLite.

## Fitur

- **Galeri resep**: grid foto makanan dengan nama dan kategori, plus
  pencarian berdasarkan nama, kategori, atau bahan.
- **Cari resep online**: kalau menu yang dicari tidak ada di database,
  aplikasi otomatis mencari di [TheMealDB](https://www.themealdb.com) dan
  menampilkan hasilnya (tanpa gambar). Resep dari internet bisa dibuka lalu
  disimpan ke ResepKu lewat tombol bookmark. Resep TheMealDB berbahasa
  Inggris, jadi kata kunci bahasa Inggris (mis. "chicken", "rice") paling
  banyak hasilnya.
- **Detail resep**: ketuk foto untuk melihat deskripsi, daftar bahan, dan
  langkah memasak yang bernomor.
- **Tambah / ubah resep**: ambil foto dari kamera atau pilih dari galeri
  (Photo Picker, tanpa izin penyimpanan), lalu isi nama, kategori,
  deskripsi, bahan, dan langkah (satu per baris).
- **Hapus resep**: data di database dan file fotonya ikut terhapus.
- **Tampilan fragment atas-bawah**: dua fragment dalam satu layar. Daftar
  resep di atas, isi resep yang dipilih di bawah. Dibuka lewat ikon di
  toolbar beranda.
- **Notifikasi**: muncul setiap resep disimpan. Kalau diketuk, langsung
  membuka resepnya. Di Android 13+ aplikasi minta izin notifikasi saat
  pertama dibuka.
- **Resep contoh**: 6 resep otomatis dimasukkan saat aplikasi pertama kali
  dibuka.

## Cara menjalankan

1. Buka folder ini lewat Android Studio (**File > Open**).
2. Tunggu Gradle sync selesai. `local.properties` akan dibuat otomatis oleh
   Android Studio.
3. Pilih emulator atau HP, lalu tekan **Run**.

Dari terminal: `./gradlew assembleDebug` (APK ada di
`app/build/outputs/apk/debug/`).

Kebutuhan: Android Studio versi terbaru (AGP 9.5, Gradle 9.6), compileSdk
36, minSdk 24 (Android 7.0).

## Struktur proyek

```
app/src/main/
  java/com/digdaya/resepku/
    data/
      Recipe.java            # model resep
      RecipeDbHelper.java    # SQLiteOpenHelper: tabel `recipes` + CRUD
      RecipeRepository.java  # menjalankan query & I/O di background thread
      ImageStorage.java      # salin, kecilkan & putar (EXIF) foto ke files/images/
      SeedData.java          # resep contoh untuk pertama kali dibuka
      MealDbApi.java         # pencarian resep di TheMealDB (HttpURLConnection + org.json)
    ui/
      MainActivity.java       # grid resep + pencarian
      RecipeAdapter.java      # adapter RecyclerView (Glide untuk gambar)
      OnlineRecipeAdapter.java # daftar hasil TheMealDB
      DetailActivity.java     # halaman resep
      EditRecipeActivity.java # form tambah/ubah + kamera/galeri
      InsetsHelper.java       # padding edge-to-edge (status bar, nav bar, keyboard)
  assets/seed/                # foto untuk resep contoh
  res/                        # layout XML, menu, drawable, strings (Bahasa Indonesia)
```

## Penyimpanan data

- Database: `resepku.db`, tabel `recipes` (`_id`, `name`, `category`,
  `description`, `ingredients`, `steps`, `image_path`, `created_at`).
- Bahan dan langkah disimpan sebagai teks, satu item per baris.
- Foto **tidak** disimpan sebagai BLOB. Setiap foto diperkecil (maks.
  1280 px), disimpan sebagai JPEG di penyimpanan internal aplikasi
  (`files/images/`), dan path-nya dicatat di kolom `image_path`.

## Kredit gambar

Foto resep contoh selain sate diambil dari [TheMealDB](https://www.themealdb.com).

## Bahan presentasi

Kerangka slide, bahan teknis, screenshot, checklist pengumpulan, dan catatan
ujian ada di [docs/](docs/README.md).
