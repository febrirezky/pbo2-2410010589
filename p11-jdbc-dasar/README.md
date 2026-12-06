  # P11 – Akses Database dengan JDBC

Nama / NPM : 2410010589
### 2. Tangkapan layar keluaran 
![Uji koneksi](<SS Uji koneksi.png>)
![Menu](<SS Menu.png>)
![Menu 1](<SS Menu 1.png>)
![Menu 2](<SS Menu 2.png>)
![Menu 3](<SS Menu 3.png>)
![Menu 4](<SS Menu 4.png>)
![Menu 5](<SS Menu 5.png>)
![Menu 6](<SS Menu 6.png>)

### 3. Jawaban eksperimen Praktikum 6
*(Draf jawaban. Lakukan setiap eksperimen satu per satu, cocokkan dengan hasil di layar Anda, lalu kembalikan seperti semula. Hapus catatan ini setelah dicocokkan.)*

| No | Eksperimen | Hasil dan penjelasan |
|---|---|---|
| 1 | Klik Stop di Laragon, lalu jalankan `UjiKoneksi`. Pesan apa yang muncul? | Muncul **"Koneksi gagal: ..."** yang berisi pesan seperti *Communications link failure* (MySQL Connector/J) karena server tidak merespons di port 3306. Kesalahan ini berupa `SQLException` sehingga ditangkap blok `catch` di `UjiKoneksi` dan program berakhir normal tanpa stack trace. Bunyi pesan dapat sedikit berbeda antarversi. |
| 2 | Ganti nama `config.properties` menjadi `config.txt`, lalu jalankan `UjiKoneksi`. Exception apa yang terjadi dan dari method mana? | **`java.lang.IllegalStateException: File config.properties tidak ditemukan. Salin config.example.properties menjadi config.properties.`** Exception dilempar oleh method `bacaKonfigurasi()` di `KoneksiDatabase`, yang dipanggil dari `KoneksiDatabase.buka()` dan `UjiKoneksi.main`. Karena `UjiKoneksi` hanya menangkap `SQLException`, program berhenti dengan stack trace. |
| 3 | Di `CrudBukuKonsol`, ubah kode `PBO-101` menjadi `PBO-001`. Mengapa INSERT ditolak? Constraint apa yang bekerja? | INSERT ditolak dengan pesan seperti `Duplicate entry 'PBO-001' for key ...` (error 1062). Constraint yang bekerja adalah **UNIQUE** pada kolom `kode` di tabel `buku`: kode PBO-001 sudah dimiliki buku lain (Core Java Fundamentals). Exception muncul dari `ps.executeUpdate()` di method `tambah()`, sehingga program berhenti sebelum `ubahStok` dan `hapus` dijalankan. |
| 4 | Di `cariJudul`, apa yang terjadi jika baris `ps.setString(1, "%" + kata + "%")` dihapus? | `executeQuery()` melempar **`SQLException`** karena parameter pertama (tanda tanya) belum diberi nilai. Pesannya kira-kira "No value specified for parameter 1" (bunyi dapat berbeda antarversi driver). Query tidak dikirim, dan program berhenti dengan exception. |

### 4. Jawaban Latihan Mandiri: menghapus anggota 2410010001
MySQL menolak penghapusan ini dengan pesan *Cannot delete or update a parent row: a foreign key constraint fails ... `fk_peminjaman_anggota`*. Anggota 2410010001 (Siti Rahmah, id 1) sudah memiliki catatan di tabel `peminjaman` yang kolom `anggota_id`-nya menunjuk ke baris anggota itu. **Foreign key** mencegah baris induk dihapus selama masih ada baris anak yang merujuknya, supaya riwayat peminjaman tidak kehilangan pemiliknya.

### 5. Deklarasi penggunaan AI
Saya menggunakan Claude (Anthropic) untuk memimbing atau membantu step step yang ada dimodul P11
