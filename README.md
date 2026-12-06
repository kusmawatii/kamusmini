# Kamus Mini Digital — Inggris ⇄ Indonesia (Java HashMap)

Aplikasi desktop berbasis Java Swing (`javax.swing`) untuk menerjemahkan kosakata secara dua arah (**Bahasa Inggris ⇄ Bahasa Indonesia**) dengan memanfaatkan struktur data **`java.util.HashMap`**. Proyek ini disusun untuk memenuhi tugas kelompok mata kuliah **Struktur Data**.

## Identitas Kelompok
1. **Siti Kirani S Ugar** (`202510370110187`) — Perancangan Antarmuka (UI/UX), Tata Letak Split-Panel & Dataset 100 Kosakata
2. **Tasya Maharani Savitri** (`202510370110215`) — Implementasi Struktur Data `HashMap` Dua Arah & Penanganan *Exception*
3. **Kusmawati** (`202510370110177`) — Fitur Katalog A–Z, Filter Kata *Real-Time*, Tambah Kosakata & Dokumentasi

---

## Penjelasan Cara Kerja Struktur Data & Fitur Utama

1. **Penerjemahan Dua Arah Menggunakan `HashMap` Ganda (`Inggris ⇄ Indonesia`):**
   Aplikasi menyimpan pasangan kosakata dalam dua objek `HashMap<String, String>`, yaitu `kamusEnId` (untuk pencarian Inggris ke Indonesia) dan `kamusIdEn` (untuk pencarian Indonesia ke Inggris). Penggunaan `HashMap` memungkinkan pencarian arti kata berlangsung instan dengan kompleksitas waktu rata-rata $O(1)$ melalui pemanggilan metode `get(key)`. Input pengguna otomatis dinormalisasi menggunakan `.trim().toLowerCase()` sehingga tidak sensitif terhadap huruf kapital atau spasi berlebih. Pengguna juga dapat membalik arah bahasa melalui tombol **Tukar Arah (`⇄`)**, menghapus teks dengan tombol **Bersihkan**, maupun menyalin hasil terjemahan ke *clipboard* melalui tombol **Salin Hasil**.

2. **Penanganan *Exception* (`KataTidakDitemukanException`):**
   Untuk menjaga kestabilan program saat pengguna mencari kosakata yang belum terdaftar di dalam kamus, aplikasi menerapkan blok `try-catch` dengan kelas pengecualian khusus `KataTidakDitemukanException`. Apabila hasil pemanggilan `get(input)` mengembalikan nilai `null`, program melempar *exception* tersebut dan menampilkan kotak dialog peringatan **`"Kata tidak ada di kamus"`**. Validasi serupa juga diterapkan apabila pengguna menekan tombol **Terjemahkan Sekarang** dalam keadaan kotak input kosong.

3. **Katalog 100+ Kosakata Populer Terurut Abjad (A–Z):**
   Pada panel sebelah kanan, seluruh pasangan kosakata yang tersimpan di `HashMap` diambil daftar kuncinya menggunakan `keySet()`, lalu diurutkan secara alfabetis dari A hingga Z memakai `Collections.sort()`. Daftar ini ditampilkan dalam bentuk tabel interaktif yang dapat diklik langsung oleh pengguna untuk menampilkan terjemahannya di panel sebelah kiri.

4. **Filter Kata *Real-Time*:**
   Aplikasi dilengkapi kolom pencarian cepat (*Filter Cepat*) yang dipasangi `DocumentListener`. Setiap kali pengguna mengetik atau menghapus huruf, program langsung menyaring isi `HashMap` berdasarkan potongan kata (*substring*) baik dari sisi Bahasa Inggris maupun Bahasa Indonesia secara langsung tanpa perlu menekan tombol cari.

5. **Penambahan Kosakata Dinamis (`HashMap.put`) & Validasi Duplikat:**
   Melalui tombol **+ Tambah Kata**, pengguna dapat menambahkan pasangan kosakata baru ke dalam kedua `HashMap` secara bersamaan. Sebelum menyimpan data dengan metode `put(key, value)`, program memeriksa keberadaan kata menggunakan `containsKey()` untuk mencegah data lama tertimpa tanpa konfirmasi pengguna.

6. **Riwayat Pencarian Terakhir:**
   Setiap kata yang berhasil diterjemahkan disimpan ke dalam struktur `LinkedList` (maksimal 4 kata terbaru) dan ditampilkan sebagai tombol pintas (*chip*) di bawah tombol terjemahkan agar pengguna dapat mengulang pencarian sebelumnya dengan satu klik.

---

## Dokumentasi Screenshot & Penjelasan Alur Pengujian

### 1. Tampilan Utama Aplikasi
![Tampilan Utama](1-Tampilan%20awal%20(2).png)
**Penjelasan:** Gambar di atas menunjukkan kondisi awal saat program dijalankan. Antarmuka terbagi menjadi dua bagian utama: panel kiri sebagai area penerjemahan (pemilih arah bahasa, kotak input kata, kotak hasil terjemahan, tombol aksi, serta riwayat pencarian) dan panel kanan sebagai katalog yang memuat 100 kosakata dasar terurut dari A sampai Z.

### 2. Pengujian Terjemahan & Riwayat Pencarian
![Hasil Terjemahan](2-Hasil%20Terjemah.png)
**Penjelasan:** Pengguna memasukkan kata `"book"` pada kolom input Bahasa Inggris dan menekan tombol **Terjemahkan Sekarang** (atau tombol `Enter`). Program mengambil nilai dari `kamusEnId.get("book")` dan langsung menampilkan arti `"buku"` pada kotak hasil terjemahan, sekaligus mencatat kata `"book"` ke dalam deretan tombol **Riwayat** di bagian bawah.

### 3. Pengujian Filter Kata *Real-Time*
![Filter Kata](3-Filter%20kata%20bo.png)
**Penjelasan:** Saat pengguna mengetikkan potongan huruf `"bo"` pada kolom **Filter Cepat**, tabel katalog di sebelah kanan langsung menyaring data secara otomatis dan hanya menampilkan kosakata yang mengandung huruf tersebut, yaitu `"about"` dan `"book"`.

### 4. Pengujian Fitur Tambah Kosakata Baru
![Tambah Kosakata](4-%20pop-up%20tambah%20kata.png)
**Penjelasan:** Pengguna menekan tombol **+ Tambah Kata** lalu mengisi kata Bahasa Inggris `"light"` beserta artinya `"lampu"`. Setelah dikonfirmasi, program menyimpannya ke kedua `HashMap` secara dua arah dan memperbarui indikator jumlah kosakata aktif di pojok kanan atas.

### 5. Pengujian Penanganan *Exception* ("Kata tidak ada di kamus")
![Peringatan Exception](5-Peringatan%20kata%20tidak%20ada%20di%20kamus.png)
**Penjelasan:** Ketika pengguna mencoba menerjemahkan kata `"pillow"` yang belum tersedia di dalam kamus, pemanggilan `get("pillow")` menghasilkan `null` sehingga program memicu `KataTidakDitemukanException` dan menampilkan dialog peringatan **`"Kata tidak ada di kamus"`** sesuai spesifikasi tugas.

---

## Cara Menjalankan Program
1. Pastikan **Java Development Kit (JDK 8 atau lebih baru)** sudah terinstal pada komputer.
2. Unduh file **`KamusMini.java`** dari repository ini.
3. Kompilasi dan jalankan program melalui terminal/CMD (atau langsung melalui IDE seperti IntelliJ IDEA, NetBeans, maupun VS Code):
   ```bash
   javac KamusMini.java
   java KamusMini
