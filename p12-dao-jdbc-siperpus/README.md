# P12 – Integrasi GUI dan Database dengan DAO (SiPerpus)

Nama / NPM : Febriawan Rezky 2410010589

## Perubahan dari Pertemuan 10
| Berkas | Perubahan |
|---|---|
| `config/Database.java` | Baru: satu-satunya tempat yang membuka koneksi (membaca `config.properties`) |
| `dao/DataAksesException.java` | Baru: pembungkus `SQLException` (unchecked) |
| `dao/jdbc/BukuDaoJdbc.java` | Baru: implementasi `BukuDao` dengan MySQL |
| `controller/BukuController.java` | Setiap aksi dibungkus `jalankan()` |
| `AplikasiBuku.java` | `BukuDaoMemori.denganContoh()` menjadi `new BukuDaoJdbc()`, judul jendela memuat "(MySQL)" |
| `Buku`, `BukuDao`, `PanelBuku`, `DialogBuku`, `JendelaBuku` (+ `.form`), `BukuTableModel` | Tidak berubah |

| No | Eksperimen | Hasil dan penjelasan |
|---|---|---|
| 1 | Tambahkan satu buku, tutup aplikasi, lalu jalankan lagi. Bandingkan dengan Pertemuan 10. | Buku yang ditambahkan **tetap ada** karena tersimpan di tabel `buku` pada MySQL. Pada Pertemuan 10 data hanya ada di `List` di memori (`BukuDaoMemori`), sehingga setelah aplikasi ditutup data hilang dan kembali ke buku contoh. |
| 2 | Pilih buku PBO-001 lalu klik Hapus. Mengapa ditolak, dan dari mana pesan tersebut berasal? | Ditolak karena buku PBO-001 sudah dipakai di tabel `peminjaman`, dan **foreign key** `fk_peminjaman_buku` melarang menghapus baris induk yang masih dirujuk. MySQL melempar `SQLIntegrityConstraintViolationException`. Kalimat "Buku tidak dapat dihapus karena sudah memiliki riwayat peminjaman." ditulis di `BukuDaoJdbc.hapus()` pada blok `catch` yang membungkusnya menjadi `DataAksesException`; `BukuController.jalankan()` lalu menampilkannya di dialog bersama detail pesan MySQL. |
| 3 | Klik Stop di Laragon, lalu klik tombol Cari. Pesan apa yang muncul? | Dialog kesalahan: **"Data buku gagal dibaca."** diikuti "Detail:" berisi pesan penyebab dari driver (pada MySQL berbunyi *Communications link failure*). Pesan dibuat `BukuDaoJdbc.query()` dan ditampilkan oleh `jalankan()`. Aplikasi **tidak berhenti**; setelah MySQL dinyalakan lagi, tombol Cari berfungsi kembali. |
| 4 | Di HeidiSQL jalankan `UPDATE buku SET judul = 'Pro Git Edisi 2' WHERE kode = 'GIT-001'`, lalu klik Cari. Mengapa tabel langsung berubah? | Tombol Cari memanggil `muatData()`, yang meminta DAO menjalankan `SELECT` baru ke database. Aplikasi tidak menyimpan salinan data sendiri (tidak ada cache), jadi hasil yang tampil selalu sama dengan isi tabel pada saat query dijalankan, termasuk perubahan dari luar aplikasi. |
| 5 | Ganti kembali `new BukuDaoJdbc()` menjadi `BukuDaoMemori.denganContoh()`. Apakah aplikasi masih berjalan saat MySQL mati? | **Ya, masih berjalan.** `BukuDaoMemori` tidak membuka koneksi apa pun karena datanya di memori. Controller dan view hanya mengenal interface `BukuDao`, sehingga tidak ada yang perlu diubah selain satu baris di `AplikasiBuku` (dan menambahkan kembali `import` untuk `BukuDaoMemori`). |

### 3. Deklarasi penggunaan AI
Saya menggunakan Claude (Anthropic) untuk membantu membuat dan memhami modul `p12-dao-jdbc-siperpus`.