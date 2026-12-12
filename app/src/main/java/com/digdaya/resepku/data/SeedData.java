package com.digdaya.resepku.data;

/** Resep contoh yang dimasukkan ke database saat aplikasi pertama kali dibuka. */
final class SeedData {

    private SeedData() {
    }

    /** Path foto diisi belakangan setelah file contoh disalin dari assets. */
    private static Recipe seed(String name, String category, String description,
                               String ingredients, String steps) {
        return new Recipe(name, category, description, ingredients, steps, null);
    }

    /** Nama file di {@code assets/seed/}, urutannya sejajar dengan {@link #recipes()}. */
    static String[] imageAssets() {
        return new String[]{
                "sate_ayam.jpg",
                "rendang.jpg",
                "nasi_goreng.jpg",
                "nasi_lemak.jpg",
                "laksa.jpg",
                "pancake_pisang.jpg",
        };
    }

    static Recipe[] recipes() {
        return new Recipe[]{
                seed(
                        "Sate Ayam Bumbu Kacang",
                        "Makanan Utama",
                        "Sate ayam bakar dengan saus kacang gurih manis, cocok disantap dengan lontong.",
                        "500 gr daging ayam fillet, potong dadu\n"
                                + "3 sdm kecap manis\n"
                                + "2 siung bawang putih, haluskan\n"
                                + "1 sdm air jeruk nipis\n"
                                + "200 gr kacang tanah goreng\n"
                                + "3 buah cabai merah\n"
                                + "2 sdm gula merah sisir\n"
                                + "250 ml air\n"
                                + "Tusuk sate secukupnya",
                        "Campur ayam dengan bawang putih, 2 sdm kecap manis, dan air jeruk nipis. Diamkan 30 menit.\n"
                                + "Tusuk 4–5 potong ayam pada setiap tusukan sate.\n"
                                + "Haluskan kacang tanah, cabai, dan gula merah, lalu masak dengan air hingga mengental.\n"
                                + "Bakar sate di atas bara sambil dioles sisa kecap dan sedikit bumbu kacang.\n"
                                + "Bolak-balik hingga matang dan sedikit gosong di pinggirnya.\n"
                                + "Sajikan dengan siraman bumbu kacang, kecap, dan bawang merah goreng."),
                seed(
                        "Rendang Daging",
                        "Makanan Utama",
                        "Daging sapi dimasak perlahan dalam santan dan rempah sampai bumbunya meresap dan kering.",
                        "1 kg daging sapi bagian paha, potong besar\n"
                                + "1 liter santan kental dari 2 butir kelapa\n"
                                + "10 butir bawang merah\n"
                                + "6 siung bawang putih\n"
                                + "10 buah cabai merah keriting\n"
                                + "3 cm jahe dan 3 cm lengkuas\n"
                                + "2 batang serai, memarkan\n"
                                + "4 lembar daun jeruk dan 1 lembar daun kunyit\n"
                                + "Garam dan gula secukupnya",
                        "Haluskan bawang merah, bawang putih, cabai, jahe, dan lengkuas.\n"
                                + "Masukkan santan, bumbu halus, serai, daun jeruk, dan daun kunyit ke wajan besar.\n"
                                + "Masak sambil terus diaduk sampai santan mendidih dan keluar minyak.\n"
                                + "Masukkan daging, kecilkan api, dan masak 3–4 jam sambil sesekali diaduk.\n"
                                + "Bumbui dengan garam dan gula, lanjutkan memasak hingga bumbu kering dan berwarna cokelat gelap."),
                seed(
                        "Nasi Goreng Ayam",
                        "Makanan Utama",
                        "Nasi goreng sederhana dengan suwiran ayam dan telur, siap dalam 15 menit.",
                        "2 piring nasi putih dingin\n"
                                + "100 gr daging ayam, potong kecil\n"
                                + "2 butir telur\n"
                                + "3 siung bawang merah, iris\n"
                                + "2 siung bawang putih, cincang\n"
                                + "2 sdm kecap manis\n"
                                + "1 sdm saus tiram\n"
                                + "Garam, merica, dan daun bawang secukupnya",
                        "Panaskan minyak, tumis bawang merah dan bawang putih hingga harum.\n"
                                + "Masukkan ayam, masak sampai berubah warna.\n"
                                + "Sisihkan ke pinggir wajan, orak-arik telur hingga setengah matang.\n"
                                + "Masukkan nasi, kecap manis, saus tiram, garam, dan merica. Aduk rata dengan api besar.\n"
                                + "Taburi daun bawang, sajikan dengan kerupuk dan acar."),
                seed(
                        "Nasi Lemak",
                        "Makanan Utama",
                        "Nasi gurih yang dimasak dengan santan dan pandan, disajikan dengan sambal, teri, dan telur.",
                        "2 cup beras, cuci bersih\n"
                                + "400 ml santan\n"
                                + "200 ml air\n"
                                + "2 lembar daun pandan, simpul\n"
                                + "2 cm jahe, memarkan\n"
                                + "1 sdt garam\n"
                                + "Teri goreng, kacang goreng, telur rebus, dan timun untuk pelengkap\n"
                                + "Sambal secukupnya",
                        "Masukkan beras, santan, air, pandan, jahe, dan garam ke dalam panci.\n"
                                + "Masak dengan api sedang hingga air terserap, lalu kecilkan api.\n"
                                + "Tutup panci dan biarkan 20 menit sampai nasi matang.\n"
                                + "Aduk perlahan dan buang pandan serta jahe.\n"
                                + "Sajikan dengan sambal, teri, kacang, telur rebus, dan irisan timun."),
                seed(
                        "Laksa Udang",
                        "Berkuah",
                        "Mi berkuah santan pedas dengan udang, tauge, dan telur.",
                        "200 gr mi kuning atau bihun\n"
                                + "250 gr udang, kupas sisakan ekor\n"
                                + "3 sdm bumbu laksa siap pakai\n"
                                + "400 ml santan\n"
                                + "500 ml kaldu ayam\n"
                                + "1 sdm kecap ikan\n"
                                + "100 gr tauge\n"
                                + "2 butir telur rebus, belah dua\n"
                                + "Daun ketumbar dan jeruk nipis",
                        "Tumis bumbu laksa dengan sedikit minyak sampai harum.\n"
                                + "Tuang kaldu dan santan, didihkan perlahan sambil diaduk.\n"
                                + "Masukkan udang dan kecap ikan, masak 3 menit sampai udang berubah warna.\n"
                                + "Seduh mi dan tauge dengan air panas, tiriskan dan tata di mangkuk.\n"
                                + "Siram dengan kuah dan udang, tambahkan telur, daun ketumbar, dan perasan jeruk nipis."),
                seed(
                        "Pancake Pisang",
                        "Camilan",
                        "Pancake lembut tanpa tepung dari pisang dan telur, cocok untuk sarapan.",
                        "2 buah pisang matang\n"
                                + "2 butir telur\n"
                                + "1/4 sdt kayu manis bubuk\n"
                                + "Sejumput garam\n"
                                + "Mentega untuk memanggang\n"
                                + "Madu atau buah segar untuk topping",
                        "Haluskan pisang dengan garpu sampai lembut.\n"
                                + "Kocok telur, lalu campur dengan pisang, kayu manis, dan garam.\n"
                                + "Panaskan wajan anti lengket dan oles sedikit mentega.\n"
                                + "Tuang 2 sdm adonan, masak 1–2 menit hingga bagian bawah kecokelatan, lalu balik.\n"
                                + "Sajikan hangat dengan madu atau buah segar."),
        };
    }
}
