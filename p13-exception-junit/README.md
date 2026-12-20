# P13 – Exception Handling dan Unit Test

Nama / NPM : 2410010589

## Isi proyek `p13-exception-junit`
Paket `id.ac.uniska.pbo2.siperpus` (paket ini wajib karena `PerpanjanganTest.java` dari dosen memakai paket tersebut).

| Lokasi | Isi |
|---|---|
| `model`, `dao`, `dao/memori` | `Buku`, `Anggota`, `Peminjaman` dan DAO di memori (tanpa MySQL) |
| `service/AturanPeminjamanException` | Custom exception **checked** untuk pelanggaran aturan peminjaman |
| `service/PeminjamanService` | `pinjam`, `kembalikan`, `hitungDenda`, dan **`perpanjang`** (Latihan Mandiri) |
| `util/Validator` | Aturan format isian |
| `DemoPeminjaman` | Demo exception dan logging |
| `src/test/.../util/ValidatorTest` | 17 test |
| `src/test/.../service/PeminjamanServiceTest` | 12 test |
| `src/test/.../service/PerpanjanganTest` | 4 test dari dosen, **tidak diubah** |

Cara menjalankan test: Clean and Build, lalu klik kanan proyek dan pilih **Test** (Maven mengunduh JUnit saat pertama kali, perlu internet).

## Tugas yang Dikumpulkan

### 1. Method `perpanjang`
`PeminjamanService.perpanjang(int peminjamanId, LocalDate tanggal)` melempar `AturanPeminjamanException` dengan pesan yang jelas jika:
- peminjaman tidak ditemukan,
- peminjaman sudah dikembalikan ("... sudah selesai sehingga tidak dapat diperpanjang."),
- peminjaman sudah pernah diperpanjang, yaitu selisih tanggal pinjam dan jatuh tempo lebih dari 7 hari ("... hanya boleh satu kali."),
- `tanggal` sudah melewati jatuh tempo ("... sudah melewati jatuh tempo ...").

Jika semua aturan terpenuhi, jatuh tempo bertambah 7 hari, perubahan disimpan lewat `peminjamanDao.ubah()`, dan kejadian dicatat dengan `LOG.info`.

### 2. Tangkapan layar Test Results (33 test lulus)
![alt text](ss-test-results.png)

### 3. Catatan hasil eksperimen Praktikum 6
*(Draf. Lakukan setiap eksperimen satu per satu, jalankan Test, cocokkan dengan hasil di layar Anda, lalu kembalikan kodenya. Hapus catatan ini setelah dicocokkan.)*

| No | Perubahan | Test yang gagal | Pesan dan arti kegagalan |
|---|---|---|---|
| 1 | `DENDA_PER_HARI` menjadi 2000 | **3 test gagal:** `kembaliTerlambatDikenaiDenda`; `hitungDendaSesuaiHariTerlambat` untuk 1 hari dan untuk 5 hari | `expected: <3000> but was: <6000>`, `expected: <1000> but was: <2000>`, `expected: <5000> but was: <10000>`. Semua test yang mengharapkan angka denda Rp1.000 per hari ikut gagal, sehingga perubahan tarif tidak lolos tanpa disadari. Test 0 hari dan -2 hari tetap lulus karena dendanya 0. |
| 2 | `Math.max(0, hariTerlambat) * DENDA_PER_HARI` menjadi `hariTerlambat * DENDA_PER_HARI` | **1 test gagal:** `hitungDendaSesuaiHariTerlambat` untuk kembali -2 hari setelah jatuh tempo | `expected: <0> but was: <-2000>`. Tanpa `Math.max`, buku yang dikembalikan lebih awal menghasilkan **denda negatif**. Test ini melindungi aturan bahwa pengembalian sebelum jatuh tempo tidak didenda. |
| 3 | Pemeriksaan `sudahKembali()` di `kembalikan` dijadikan komentar | **1 test gagal:** "Mengembalikan dua kali ditolak" | `Expected AturanPeminjamanException to be thrown, but nothing was thrown.` Buku bisa dikembalikan dua kali sehingga stok bertambah dua kali. |
| 4 | Anotasi `@BeforeEach` dihapus dari `PeminjamanServiceTest` | **8 test gagal** (semua test non-parameterized); 4 test `hitungDenda` tetap lulus | `NullPointerException ... because "this.bukuDao" is null` (atau `this.buku` dan `this.anggota`), karena `siapkanData()` tidak dijalankan sebelum test, sehingga `bukuDao`, `buku`, dan `anggota` belum dibuat. Test `hitungDenda` lulus karena memanggil method `static` yang tidak butuh data tersebut. |

### 4. Deklarasi penggunaan AI
Saya menggunakan Claude (Anthropic) untuk menjalankan Test sendiri di NetBeans, memastikan 33 test lulus tanpa mengubah `PerpanjanganTest.java`, dan mencocokkan catatan eksperimen dengan hasil di layar saya.