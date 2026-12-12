# Kerangka Slide Presentasi ResepKu

Total 15 slide. Kalau tiap slide sekitar 40–60 detik, ditambah demo,
totalnya kira-kira 10–12 menit. Sesuaikan kalau dosen ngasih batas waktu.

## Pembagian ke 3 anggota

| Bagian | Slide | Yang presentasi |
|---|---|---|
| Pembuka dan gambaran aplikasi | 1–3 | Anggota 1 `[ISI: nama]` |
| Mockup UI dan alur aplikasi | 4–10 | Anggota 2 `[ISI: nama]` |
| SQLite, API, dan library | 11–13 | Anggota 3 `[ISI: nama]` |
| Demo dan penutup | 14–15 | Anggota 1 (demo), semua anggota jawab pertanyaan |

Tiap anggota sebaiknya juga ngerti bagian yang lain, soalnya pertanyaan
dosen bisa ke siapa aja.

---

## Slide 1: Judul

- **ResepKu**: Aplikasi Buku Resep Android
- Mata kuliah Mobile Programming, kelas `[ISI: kelas]`
- Anggota kelompok:
  - `[ISI: nama]` – `[ISI: NIM]`
  - `[ISI: nama]` – `[ISI: NIM]`
  - `[ISI: nama]` – `[ISI: NIM]`

## Slide 2: Latar belakang dan ide

- Resep masakan sering tersebar di mana-mana: screenshot, catatan, grup chat.
- ResepKu ngumpulin resep di satu tempat, lengkap dengan foto, bahan, dan
  langkah masak, dan semuanya tetap bisa dibuka tanpa internet.
- Kalau resep yang dicari belum ada, aplikasi otomatis nyari di internet.

> Catatan pembicara: tekankan kalau syarat tugas (API/SQLite) dipenuhi
> dua-duanya. SQLite buat data offline, API buat nyari resep baru.

## Slide 3: Fitur utama

1. Galeri resep dalam bentuk grid foto. Ketuk foto buat lihat resepnya.
2. Tambah, ubah, dan hapus resep sendiri, dengan foto dari kamera atau galeri.
3. Pencarian berdasarkan nama, kategori, atau bahan.
4. Kalau tidak ketemu, cari otomatis di TheMealDB (API).
5. Resep dari internet bisa disimpan ke HP.
6. Notifikasi "Resep tersimpan". Kalau diketuk, langsung kebuka resepnya.
7. Tampilan fragment atas-bawah: daftar resep di atas, isi resep di bawah.
8. Ada 6 resep contoh waktu aplikasi pertama kali dibuka.

## Slide 4: Mockup UI – Beranda

- Screenshot: `screenshots/01-beranda.jpg`
- Poin: grid 2 kolom (3 kolom di tablet), tombol "Tambah Resep", ikon cari
  di kanan atas.

## Slide 5: Mockup UI – Detail resep

- Screenshot: `screenshots/02-detail-resep.jpg` dan
  `screenshots/03-detail-langkah.jpg` (taruh berdampingan)
- Poin: foto besar yang mengecil waktu di-scroll, kategori, daftar bahan,
  langkah bernomor, tombol ubah dan hapus.

## Slide 6: Mockup UI – Tambah resep

- Screenshot: `screenshots/04-form-tambah.jpg`,
  `screenshots/05-pilih-sumber-foto.jpg`, `screenshots/06-form-terisi.jpg`
- Poin: foto bisa dari kamera atau galeri, bahan dan langkah ditulis satu
  per baris, nama/bahan/langkah wajib diisi.

## Slide 7: Mockup UI – Simpan dan hapus

- Screenshot: `screenshots/07-resep-tersimpan.jpg` dan
  `screenshots/08-konfirmasi-hapus.jpg`
- Screenshot tambahan: `screenshots/13-notifikasi.jpg`
- Poin: resep baru langsung muncul paling atas, terus muncul notifikasi
  "Resep baru tersimpan" yang bisa diketuk buat buka resepnya. Hapus selalu
  minta konfirmasi dulu.

## Slide 8: Mockup UI – Cari resep online

- Screenshot: `screenshots/10-cari-online-chicken.jpg`,
  `screenshots/11-detail-resep-online.jpg`,
  `screenshots/12-simpan-resep-online.jpg`
- Poin: kalau "chicken" belum ada di HP, hasil dari TheMealDB muncul.
  Resep online bisa dibuka lalu disimpan lewat tombol bookmark.

## Slide 9: Mockup UI – Fragment atas-bawah

- Screenshot: `screenshots/14-fragment-atas-bawah.jpg`
- Dibuka lewat ikon dua kotak di toolbar beranda.
- Poin: satu Activity berisi dua fragment. Fragment atas nampilin daftar
  resep dari SQLite. Waktu resep diketuk, fragment bawah nampilin bahan dan
  langkahnya, dan resep yang dipilih ke-highlight. Pilihan tetap ada
  walaupun layar diputar.

> Catatan pembicara: jelasin kalau dua fragment-nya nggak saling panggil
> langsung. Fragment atas ngirim id resep lewat Fragment Result API, terus
> fragment bawah ngambil datanya sendiri dari SQLite. Detailnya ada di
> `bahan-teknis.md` bagian "Fragment atas-bawah".

## Slide 10: Alur aplikasi

- Pakai diagram navigasi dari `bahan-teknis.md` (bagian "Alur layar").
- 4 layar (Activity): Beranda, Detail, Tambah/Ubah, dan Atas-Bawah (berisi 2 fragment).

## Slide 11: SQLite

- Bahan: `bahan-teknis.md` bagian "SQLite".
- Isi slide:
  - Database `resepku.db`, 1 tabel `recipes` (tampilkan tabel kolomnya).
  - `SQLiteOpenHelper`: `onCreate` bikin tabel dan isi 6 resep contoh.
  - Operasi CRUD: `insert`, `query`, `update`, `delete`.
  - Foto disimpan sebagai file, yang masuk database cuma path-nya.
  - Query jalan di background thread biar tampilan nggak nge-lag.

## Slide 12: API – TheMealDB

- Bahan: `bahan-teknis.md` bagian "API TheMealDB".
- Isi slide:
  - Endpoint: `GET /api/json/v1/1/search.php?s={nama}`
  - Contoh respons JSON yang dipotong (nama, kategori, bahan, instruksi).
  - Kapan dipanggil: cuma kalau pencarian lokal kosong, nunggu user
    berhenti ngetik 0,6 detik, minimal 2 huruf.
  - Diolah pakai `HttpURLConnection` + `org.json`, dua-duanya bawaan Android.

## Slide 13: Library yang dipakai

- Bahan: tabel "Library" di `bahan-teknis.md`.
- Tampilkan 5–6 yang paling penting: Material Components, RecyclerView,
  Glide, Photo Picker (Activity Result API), Notifikasi (NotificationCompat),
  FileProvider.

## Slide 14: Demo

- Demo langsung di emulator/HP. Urutan yang disarankan:
  1. Buka aplikasi, ketuk Sate Ayam, scroll resepnya.
  2. Tambah resep baru dengan foto dari galeri, lalu simpan.
  3. Cari "lasagne": hasil API muncul, buka, lalu simpan.
  4. Buka tampilan atas-bawah, ketuk beberapa resep di daftar atas.
  5. Hapus resep yang barusan dibuat.
- Pastikan HP/emulator nyambung internet buat langkah 3.
- Siapin video rekaman demo sebagai cadangan kalau internet di kelas
  bermasalah.

## Slide 15: Penutup

- Kesimpulan singkat: aplikasi memenuhi syarat SQLite + API.
- Link kode: `[ISI: link repo GitHub]`
- Terima kasih, sesi tanya jawab.

---

## Pertanyaan yang mungkin ditanya dosen

| Pertanyaan | Jawaban singkat |
|---|---|
| Kenapa foto nggak disimpan di SQLite (BLOB)? | Foto ukurannya besar, bikin database berat dan lambat dibaca. Yang lebih umum: simpan file di penyimpanan internal, path-nya di database. |
| Kenapa query database nggak di main thread? | Operasi database/network di main thread bisa bikin aplikasi nge-freeze (ANR). Kami pakai `ExecutorService`, hasilnya dikirim balik ke UI lewat `Handler`. |
| Kenapa pakai Photo Picker, bukan izin baca storage? | Photo Picker nggak butuh izin storage, user cuma ngasih akses ke foto yang dia pilih. Lebih aman. |
| Apa yang terjadi kalau tidak ada internet? | Resep lokal tetap bisa dibuka. Pencarian online nampilin pesan error yang bisa diketuk buat coba lagi. |
| Kalau skema tabel berubah gimana? | Naikkan `DATABASE_VERSION`, terus tambah `ALTER TABLE` di `onUpgrade` supaya data user nggak hilang. |
| Notifikasinya muncul kapan? | Setiap resep berhasil disimpan (resep baru, hasil edit, atau dari API). Di Android 13 ke atas, aplikasi minta izin notifikasi dulu waktu pertama dibuka. Kalau user nolak, aplikasi tetap jalan normal tanpa notifikasi. |
| Pakai fragment di mana? | Di layar "Resep Atas-Bawah": `RecipeListFragment` (atas) dan `RecipePreviewFragment` (bawah), dua-duanya dipasang di `activity_split_view.xml` lewat `FragmentContainerView`. |
| Gimana dua fragment-nya berkomunikasi? | Lewat Fragment Result API. Fragment atas panggil `setFragmentResult("recipe_selected", bundle)`, fragment bawah dengerin key yang sama pakai `setFragmentResultListener`. Jadi dua-duanya nggak saling kenal langsung. |
| Kenapa pilihannya nggak hilang waktu layar diputar? | Id resep yang dipilih disimpan di `onSaveInstanceState`, terus dibaca lagi di `onViewCreated`. |
