# Catatan Belajar Ujian: SQLite dan Fragment Atas-Bawah

Kisi-kisi ujian: **SQLite** dan **fragment atas-bawah**. Dua-duanya bisa
dipelajari langsung dari kode ResepKu. Bagian fragment di bawah pakai contoh
kecil yang disederhanakan dulu, terus dihubungkan ke kode ResepKu.

---

## 1. SQLite

### Langkah dasar

1. Bikin class turunan `SQLiteOpenHelper`.
2. Di constructor, kasih nama database dan versinya.
3. `onCreate()`: jalankan `CREATE TABLE`. Cuma dipanggil sekali, waktu
   database pertama kali dibuat.
4. `onUpgrade()`: dipanggil kalau `DATABASE_VERSION` dinaikkan.
5. Baca data pakai `getReadableDatabase()`, ubah data pakai
   `getWritableDatabase()`.

### Contoh dari ResepKu

Semua ada di
[RecipeDbHelper.java](../../app/src/main/java/com/digdaya/resepku/data/RecipeDbHelper.java).

**Bikin tabel** (`onCreate`):

```java
@Override
public void onCreate(SQLiteDatabase db) {
    db.execSQL("CREATE TABLE recipes ("
            + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "name TEXT NOT NULL, "
            + "ingredients TEXT NOT NULL, "
            + "steps TEXT NOT NULL)");
}
```

**Insert** pakai `ContentValues`:

```java
ContentValues v = new ContentValues();
v.put("name", "Nasi Goreng");
v.put("ingredients", "Nasi\nTelur");
v.put("steps", "Tumis bumbu\nMasukkan nasi");
long id = getWritableDatabase().insert("recipes", null, v); // hasilnya id baris baru, -1 kalau gagal
```

**Select** semua data, terus dibaca pakai `Cursor`:

```java
List<String> names = new ArrayList<>();
try (Cursor c = getReadableDatabase().query("recipes", null, null, null, null, null, "_id DESC")) {
    while (c.moveToNext()) {
        names.add(c.getString(c.getColumnIndexOrThrow("name")));
    }
}
```

**Select dengan kondisi** (pakai `?` biar aman dari SQL injection):

```java
Cursor c = db.query("recipes", null, "name LIKE ?", new String[]{"%" + keyword + "%"},
        null, null, null);
// atau: db.rawQuery("SELECT * FROM recipes WHERE name LIKE ?", new String[]{"%" + keyword + "%"});
```

**Update**:

```java
ContentValues v = new ContentValues();
v.put("name", "Nasi Goreng Spesial");
int jumlah = db.update("recipes", v, "_id = ?", new String[]{String.valueOf(id)});
```

**Delete**:

```java
int jumlah = db.delete("recipes", "_id = ?", new String[]{String.valueOf(id)});
```

### Yang sering ditanya / sering salah

- `onCreate()` **tidak** jalan lagi kalau database sudah ada. Kalau ubah
  struktur tabel waktu ngerjain ujian, uninstall aplikasi dulu atau naikkan
  versi database.
- Selalu tutup `Cursor` (pakai `try (...) {}` atau `c.close()`).
- `insert()` mengembalikan id baris baru; `update()` dan `delete()`
  mengembalikan jumlah baris yang berubah.
- Nama kolom `_id` adalah kebiasaan Android, dibutuhkan kalau pakai
  `CursorAdapter`.

---

## 2. Fragment Atas-Bawah

Satu Activity dibagi dua: fragment atas dan fragment bawah. Contoh paling
umum: fragment atas untuk input, fragment bawah untuk menampilkan hasilnya.

### Struktur file

```
TopFragment.java       + fragment_top.xml      (EditText + Button)
BottomFragment.java    + fragment_bottom.xml   (TextView)
MainActivity.java      + activity_main.xml     (dua FragmentContainerView)
```

### activity_main.xml

Dua `FragmentContainerView`, masing-masing `layout_weight="1"` biar
tingginya dibagi rata atas-bawah:

```xml
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/top_container"
        android:name="com.example.app.TopFragment"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />

    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/bottom_container"
        android:name="com.example.app.BottomFragment"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />
</LinearLayout>
```

`android:name` langsung masang fragment-nya, jadi `MainActivity` cukup
`setContentView(R.layout.activity_main)`.

Kalau mau dipasang lewat kode (misalnya biar bisa diganti-ganti), hapus
`android:name`, terus di `MainActivity.onCreate`:

```java
if (savedInstanceState == null) {
    getSupportFragmentManager().beginTransaction()
            .replace(R.id.top_container, new TopFragment())
            .replace(R.id.bottom_container, new BottomFragment())
            .commit();
}
```

Cek `savedInstanceState == null` biar fragment nggak dobel waktu layar
diputar.

### TopFragment.java: kirim data ke fragment bawah

```java
public class TopFragment extends Fragment {

    public TopFragment() {
        super(R.layout.fragment_top);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EditText input = view.findViewById(R.id.input);
        Button kirim = view.findViewById(R.id.btn_kirim);

        kirim.setOnClickListener(v -> {
            Bundle data = new Bundle();
            data.putString("teks", input.getText().toString());
            getParentFragmentManager().setFragmentResult("kirim_ke_bawah", data);
        });
    }
}
```

### BottomFragment.java: terima data dari fragment atas

```java
public class BottomFragment extends Fragment {

    public BottomFragment() {
        super(R.layout.fragment_bottom);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TextView hasil = view.findViewById(R.id.hasil);

        getParentFragmentManager().setFragmentResultListener("kirim_ke_bawah",
                getViewLifecycleOwner(), (key, bundle) ->
                        hasil.setText(bundle.getString("teks")));
    }
}
```

Dua fragment **tidak** saling panggil langsung. Fragment atas ngirim
"hasil" lewat `FragmentManager`, fragment bawah dengerin key yang sama
(`"kirim_ke_bawah"`).

### Gabungan SQLite + fragment (kemungkinan soal ujian)

Pola yang paling mungkin keluar:

- **Fragment atas**: form input (misalnya nama dan harga) + tombol Simpan.
  Tombol Simpan → `insert()` ke SQLite → kirim sinyal ke fragment bawah.
- **Fragment bawah**: `RecyclerView`/`ListView` yang nampilin isi tabel.
  Waktu terima sinyal, panggil `query()` lagi dan refresh list-nya.

### Contoh nyata di ResepKu

Layar "Resep Atas-Bawah" pakai pola yang sama persis:

| Bagian | File |
|---|---|
| Activity + layout 2 fragment | [SplitViewActivity.java](../../app/src/main/java/com/digdaya/resepku/ui/SplitViewActivity.java), [activity_split_view.xml](../../app/src/main/res/layout/activity_split_view.xml) |
| Fragment atas (list dari SQLite, kirim id) | [RecipeListFragment.java](../../app/src/main/java/com/digdaya/resepku/ui/RecipeListFragment.java) |
| Fragment bawah (terima id, ambil dari SQLite) | [RecipePreviewFragment.java](../../app/src/main/java/com/digdaya/resepku/ui/RecipePreviewFragment.java) |

Bedanya dengan contoh di atas: yang dikirim cuma id resep, terus fragment
bawah ambil datanya sendiri dari SQLite pakai `getById()`. Kalau soal ujian
minta "input di atas, list di bawah", tinggal dibalik: fragment atas
`insert()`, kirim sinyal, fragment bawah panggil `query()` lagi.

### Hal penting soal fragment

- Inflate layout di constructor `super(R.layout.xxx)` atau di
  `onCreateView`, terus cari view di `onViewCreated`.
- Pakai `getViewLifecycleOwner()` buat listener yang menyentuh view, biar
  nggak crash setelah view fragment dihancurkan.
- `getParentFragmentManager()` = FragmentManager milik Activity (yang
  sama buat fragment atas dan bawah). `getChildFragmentManager()` = buat
  fragment di dalam fragment.
- Butuh dependency `androidx.fragment` (sudah ikut kalau pakai
  `appcompat`).
