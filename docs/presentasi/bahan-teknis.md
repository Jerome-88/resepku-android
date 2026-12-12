# Bahan Teknis ResepKu

Bahan buat slide 9–12 (alur, SQLite, API, library). Link ke kode bisa
diklik langsung di GitHub.

## Ringkasan teknologi

| Hal | Isinya |
|---|---|
| Bahasa | Java 11 |
| Tampilan | XML layout + View Binding, Material Design 3 |
| Minimal Android | Android 7.0 (API 24) |
| Target Android | API 36 |
| Build | Android Gradle Plugin 9.5, Gradle 9.6 |
| Penyimpanan | SQLite (`SQLiteOpenHelper`) + file foto di penyimpanan internal |
| API | TheMealDB (gratis, tanpa API key) |

## Struktur kode

```
app/src/main/java/com/digdaya/resepku/
  data/
    Recipe.java            model data satu resep
    RecipeDbHelper.java    SQLite: bikin tabel, CRUD, isi resep contoh
    RecipeRepository.java  jalankan database & network di background thread
    MealDbApi.java         panggil API TheMealDB dan ubah JSON jadi Recipe
    ImageStorage.java      simpan, kecilkan, dan putar foto
    SeedData.java          6 resep contoh
  ui/
    MainActivity.java        beranda: grid resep + pencarian
    SplitViewActivity.java   layar fragment atas-bawah
    RecipeListFragment.java  fragment ATAS: daftar resep
    RecipePreviewFragment.java fragment BAWAH: isi resep yang dipilih
    RecipeRowAdapter.java    adapter baris resep di fragment atas
    DetailActivity.java      halaman resep (lokal atau dari API)
    EditRecipeActivity.java  form tambah/ubah resep
    RecipeAdapter.java       adapter grid resep
    OnlineRecipeAdapter.java adapter list hasil API
    RecipeNotifications.java notifikasi "resep tersimpan" + izin notifikasi
    InsetsHelper.java        atur jarak dari status bar, navigation bar, dan keyboard
```

## Alur layar

```mermaid
flowchart LR
    A[Beranda<br/>MainActivity] -- ketuk foto resep --> B[Detail Resep<br/>DetailActivity]
    A -- tombol Tambah Resep --> C[Form Resep<br/>EditRecipeActivity]
    A -- ikon atas-bawah --> F[Resep Atas-Bawah<br/>SplitViewActivity<br/>2 fragment]
    F -- Buka resep lengkap --> B
    B -- tombol Ubah --> C
    B -- tombol Hapus --> A
    C -- Simpan --> A
    A -- cari, tidak ada di HP --> D[Hasil TheMealDB]
    D -- ketuk hasil --> E[Detail Resep Online<br/>DetailActivity]
    E -- tombol Simpan --> B
```

## Alur pencarian (SQLite dulu, baru API)

```mermaid
flowchart TD
    Q[User ngetik di kolom cari] --> L[Query SQLite:<br/>nama / kategori / bahan LIKE]
    L --> F{Ada hasil?}
    F -- Ya --> G[Tampilkan grid resep lokal]
    F -- Tidak --> M{Minimal 2 huruf?}
    M -- Tidak --> K[Tampilkan pesan kosong]
    M -- Ya --> W[Tunggu 0,6 detik<br/>setelah user berhenti ngetik]
    W --> API[GET TheMealDB search.php]
    API --> R{Hasil?}
    R -- Ada --> S[Tampilkan list resep online]
    R -- Kosong --> N[Pesan: tidak ditemukan]
    R -- Gagal koneksi --> E[Pesan error + Coba lagi]
```

## SQLite

Database `resepku.db`, versi 1, berisi satu tabel `recipes`:

| Kolom | Tipe | Keterangan |
|---|---|---|
| `_id` | INTEGER PRIMARY KEY AUTOINCREMENT | ID resep |
| `name` | TEXT NOT NULL | Nama makanan |
| `category` | TEXT | Kategori, misalnya "Makanan Utama" |
| `description` | TEXT | Deskripsi singkat |
| `ingredients` | TEXT NOT NULL | Bahan, satu bahan per baris |
| `steps` | TEXT NOT NULL | Langkah masak, satu langkah per baris |
| `image_path` | TEXT | Lokasi file foto, boleh kosong |
| `created_at` | INTEGER NOT NULL | Waktu dibuat (milidetik), dipakai buat urutan |

Kode penting di [RecipeDbHelper.java](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java):

| Bagian | Baris | Fungsinya |
|---|---|---|
| `SQL_CREATE` | [35](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L35) | Perintah `CREATE TABLE` |
| `onCreate()` | [53](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L53) | Bikin tabel + isi 6 resep contoh |
| `onUpgrade()` | [59](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L59) | Tempat migrasi kalau skema berubah |
| `getAll(query)` | [66](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L66) | `SELECT` + pencarian `LIKE`, urut terbaru |
| `getById(id)` | [83](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L83) | Ambil satu resep |
| `insert()` | [90](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L90) | Tambah resep |
| `update()` | [96](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L96) | Ubah resep |
| `delete(id)` | [101](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java#L101) | Hapus resep |

Poin yang bisa dijelasin di slide:

- **Foto tidak disimpan di database.** Foto diperkecil maksimal 1280 px,
  disimpan sebagai JPEG di folder `files/images/` milik aplikasi, dan
  database cuma nyimpen path-nya. Waktu resep dihapus, file fotonya ikut
  dihapus.
- **Pencarian pakai parameter `?`**, bukan string yang digabung langsung,
  jadi aman dari SQL injection.
- **Database diakses di background thread** lewat
  [RecipeRepository.java](../../app/src/main/java/com/digdaya/resepku/data/RecipeRepository.java),
  hasilnya dikirim balik ke UI pakai `Handler`.

## API TheMealDB

- Situs: https://www.themealdb.com/api.php
- Gratis, tanpa API key (pakai key tes `1`).
- Endpoint yang dipakai:

```
GET https://www.themealdb.com/api/json/v1/1/search.php?s=lasagne
```

Contoh respons (dipotong):

```json
{
  "meals": [
    {
      "strMeal": "Lasagne",
      "strCategory": "Pasta",
      "strArea": "Italian",
      "strInstructions": "Heat the oil in a large saucepan...",
      "strIngredient1": "Olive Oil",
      "strMeasure1": "1 tblsp",
      "strIngredient2": "Bacon",
      "strMeasure2": "2"
    }
  ]
}
```

Kalau tidak ketemu, respons-nya `{"meals": null}`.

Cara aplikasi ngolah respons ini
([MealDbApi.java](../../app/src/main/java/com/digdaya/resepku/data/MealDbApi.java)):

1. Request pakai `HttpURLConnection` (timeout 10 detik).
2. JSON dibaca pakai `org.json` (`JSONObject`, `JSONArray`).
3. `strIngredient1–20` dan `strMeasure1–20` digabung jadi daftar bahan,
   misalnya "1 tblsp Olive Oil".
4. `strInstructions` dipecah per baris jadi langkah masak, label seperti
   "STEP 1" dibuang.
5. Hasilnya diubah jadi objek `Recipe` yang sama dengan resep lokal, jadi
   bisa langsung ditampilkan dan disimpan ke SQLite.

Pemanggilan API ada di `searchOnline()` di
[MainActivity.java](../../app/src/main/java/com/digdaya/resepku/ui/MainActivity.java#L173).

Batasan: resep TheMealDB berbahasa Inggris dan kebanyakan masakan
internasional, jadi masakan lokal seperti "soto" kemungkinan tidak ada.

## Library

| Library | Versi | Dipakai buat |
|---|---|---|
| Material Components | 1.14.0 | Tema Material 3, kartu, tombol, form input, dialog, toolbar yang mengecil waktu di-scroll |
| Fragment | 1.8.5 | Layar atas-bawah: `FragmentContainerView` dan Fragment Result API |
| RecyclerView | 1.4.0 | Grid resep dan list hasil API |
| Glide | 4.16.0 | Nampilin foto di grid dan detail dengan cepat (cache + resize otomatis) |
| AndroidX Activity (Activity Result API) | 1.13.0 | Photo Picker buat pilih foto dari galeri, `TakePicture` buat kamera, edge-to-edge |
| AndroidX AppCompat | 1.8.0 | Dasar Activity dan SearchView di toolbar |
| ConstraintLayout | 2.2.2 | Bikin foto di kartu grid tetap kotak (rasio 1:1) |
| Notifikasi (NotificationCompat, AndroidX Core) | bawaan AppCompat | Notifikasi "resep tersimpan": channel notifikasi, izin `POST_NOTIFICATIONS` (Android 13+), `PendingIntent` buat buka resep waktu diketuk |
| ExifInterface | 1.4.1 | Baca orientasi foto dari kamera biar nggak miring |
| FileProvider (AndroidX Core) | bawaan AppCompat | Ngasih alamat file sementara ke aplikasi kamera |
| SQLiteOpenHelper | bawaan Android | Database lokal |
| HttpURLConnection + org.json | bawaan Android | Request dan baca JSON dari API |

Kalau slide-nya terbatas, pilih: **SQLite, TheMealDB, Glide, Material
Components, RecyclerView, Photo Picker, Notifikasi**.

## Fragment atas-bawah

Layar "Resep Atas-Bawah" dibuka dari ikon dua kotak di toolbar beranda.

```mermaid
flowchart TB
    subgraph SplitViewActivity
        T[Fragment ATAS<br/>RecipeListFragment<br/>daftar resep dari SQLite]
        B[Fragment BAWAH<br/>RecipePreviewFragment<br/>bahan + langkah]
    end
    T -- "setFragmentResult('recipe_selected', id)" --> FM[(FragmentManager)]
    FM -- "setFragmentResultListener" --> B
    B -- "getById(id)" --> DB[(SQLite)]
    T -- "getAll()" --> DB
```

- **Layout**
  ([activity_split_view.xml](../../app/src/main/res/layout/activity_split_view.xml)):
  dua `FragmentContainerView` di dalam `LinearLayout` vertikal, masing-masing
  `layout_weight="1"`, jadi tingginya dibagi rata. Fragment dipasang lewat
  `android:name`.
- **Fragment atas**
  ([RecipeListFragment.java](../../app/src/main/java/com/digdaya/resepku/ui/RecipeListFragment.java)):
  ambil semua resep dari SQLite di `onResume`. Waktu baris diketuk, kirim
  id-nya pakai `getParentFragmentManager().setFragmentResult(...)`.
- **Fragment bawah**
  ([RecipePreviewFragment.java](../../app/src/main/java/com/digdaya/resepku/ui/RecipePreviewFragment.java)):
  dengerin key yang sama pakai `setFragmentResultListener(...,
  getViewLifecycleOwner(), ...)`, terus ambil resepnya dari SQLite dan
  tampilkan. Tombol "Buka resep lengkap" buka `DetailActivity`.
- **Rotasi layar**: id resep yang dipilih disimpan di `onSaveInstanceState`
  di kedua fragment, jadi pilihan dan isi bawah tetap ada.

## Notifikasi

Kodenya ada di
[RecipeNotifications.java](../../app/src/main/java/com/digdaya/resepku/ui/RecipeNotifications.java).

1. **Izin**: Android 13+ wajib minta izin `POST_NOTIFICATIONS` saat
   runtime. Aplikasi minta sekali waktu pertama dibuka, pakai
   `ActivityResultContracts.RequestPermission`.
2. **Channel**: Android 8+ wajib punya notification channel. ResepKu bikin
   channel "Resep tersimpan" (`NotificationChannelCompat`).
3. **Isi notifikasi**: dibuat pakai `NotificationCompat.Builder`: ikon,
   judul ("Resep baru tersimpan" / "Resep diperbarui"), teks, dan warna.
4. **Aksi waktu diketuk**: `PendingIntent` ke `DetailActivity` dengan id
   resepnya. Dibuat lewat `TaskStackBuilder`, jadi tombol back balik ke
   beranda.
5. Id notifikasi = id resep. Waktu resep dihapus, notifikasinya ikut
   dihapus.
