# P10 – Class Diagram dan Struktur Proyek MVC (SiPerpus)

Nama / NPM : Febriawan Rezky 2410010589

## Struktur paket `id.ac.uniska.pbo2.p10`
| Paket | Isi | Peran |
|       |     |       |
| `model` | `Buku` (record) | Data |
| `dao` | `BukuDao` (interface) | Kontrak akses data |
| `dao.memori` | `BukuDaoMemori` | Penyimpanan di memori beserta data contoh |
| `view` | `PanelBuku` (JPanel Form), `DialogBuku` (JDialog Form), `JendelaBuku` (JFrame Form), `BukuTableModel` | Tampilan Swing yang disusun di GUI Builder |
| `controller` | `BukuController` | Penghubung view dan DAO |
| (akar) | `AplikasiBuku` | Merakit model, view, dan controller |

Cara menjalankan: Clean and Build, lalu Run File pada `AplikasiBuku`.
### Jawaban eksperimen Praktikum 6


| No | Eksperimen | Hasil dan penjelasan |
|---|---|---|
| 1 | `BukuDaoMemori.denganContoh()` diganti `new BukuDaoMemori()`. Apa yang tampil, dan kelas mana yang perlu diubah? | Tabel **kosong** dan status menampilkan "Menampilkan 0 buku"; tombol Ubah dan Hapus nonaktif. Hanya **`AplikasiBuku`** yang diubah (satu baris). `BukuController`, `PanelBuku`, dan `BukuDaoMemori` tidak berubah karena controller hanya mengenal interface `BukuDao`. |
| 2 | Tambahkan buku berkode PBO-001. Perhatikan isi dialog yang muncul kembali. | Muncul dialog kesalahan "Kode PBO-001 sudah dipakai buku lain." Setelah OK, dialog Tambah Buku **terbuka lagi dengan isian sebelumnya masih terisi** (kode, judul, penulis, tahun, stok). Controller menyimpan `isian` dan memberikannya sebagai `awal` pada pemanggilan dialog berikutnya, sehingga pengguna tidak perlu mengetik ulang. |
| 3 | Pindahkan pemanggilan `dao.hapus` ke dalam `PanelBuku`. Kelas apa yang harus diimpor, dan mengapa melanggar MVC? | `PanelBuku` harus mengimpor **`BukuDao`** (dan memegang referensi DAO). Ini melanggar MVC karena view jadi mengetahui cara data disimpan dan mengambil tugas controller. Aturan praktisnya: view tidak memanggil DAO secara langsung. Jika penyimpanan diganti, view ikut harus diubah. |
| 4 | Tambahkan `List<Buku> stokHabis();` pada `BukuDao`. Kelas mana yang langsung gagal dikompilasi, dan mengapa? | **`BukuDaoMemori`** gagal dikompilasi dengan pesan bahwa kelas itu "is not abstract and does not override abstract method stokHabis()". Kelas yang `implements` interface wajib mengimplementasikan semua method-nya. `BukuController` dan view tetap dapat dikompilasi karena hanya memakai interface. |
| 5 | Tambahkan tombol Cetak ke `tombolPanel` tanpa event. Kelas mana yang diubah agar tombol itu bekerja, dan mengapa bukan `PanelBuku`? | Kelas yang diubah adalah **`BukuController`**, yang memasang listener (`addActionListener`) pada tombol dan memanggil model. `PanelBuku` hanya menyusun tampilan dan menyediakan getter (perlu menambah `getCetakButton()` agar controller dapat mengaksesnya), tetapi tidak memuat logika aksi. Karena itu aksi tombol tidak ditulis di `PanelBuku`. |

### 3. Deklarasi penggunaan AI
Saya menggunakan Claude untuk memahami modul PBO2 p10. Semua file saya buka di tab Design NetBeans, saya jalankan, dan saya cocokkan hasilnya dengan pengamatan sendiri.
