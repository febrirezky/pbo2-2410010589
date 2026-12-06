package id.ac.uniska.pbo2.p11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * CRUD tabel anggota (Latihan Mandiri Pertemuan 11) dengan tampilan menu console.
 *
 * Lima method akses data (tambah, tampilkanSemua, cariNama, ubahEmail, hapusNpm) memakai
 * PreparedStatement dan try-with-resources. Method lain hanya mengurus tampilan dan validasi.
 */
public class CrudAnggotaKonsol {

    private static final int LEBAR = 64;
    private static final String NPM_UJI = "2410099999";
    private static final Pattern POLA_NPM = Pattern.compile("\\d{10}");
    private static final Pattern POLA_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    // ------------------------------------------------------------------
    // main: menu utama
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            cetakHeader();
            boolean lanjut = true;
            while (lanjut) {
                cetakMenu();
                String pilihan = baca(in, "Pilih menu [0-6]: ");
                if (pilihan == null) {
                    break; // input habis
                }
                try {
                    switch (pilihan) {
                        case "1" -> menuTambah(in);
                        case "2" -> menuTampilkan();
                        case "3" -> menuCari(in);
                        case "4" -> menuUbahEmail(in);
                        case "5" -> menuHapus(in);
                        case "6" -> menuDemo();
                        case "0" -> lanjut = false;
                        default -> gagal("Pilihan tidak valid. Masukkan angka 0 sampai 6.");
                    }
                } catch (SQLException | IllegalStateException e) {
                    tampilkanKesalahan(e);
                }
                if (lanjut) {
                    kembaliKeMenu(in);
                }
            }
        }
        System.out.println();
        System.out.println("=".repeat(LEBAR));
        System.out.println("  Terima kasih. Program selesai.");
        System.out.println("=".repeat(LEBAR));
    }

    // ------------------------------------------------------------------
    // Akses data: PreparedStatement + try-with-resources
    // ------------------------------------------------------------------

    /** CREATE: menyimpan anggota baru dan mengembalikan id yang dibuat MySQL. */
    static int tambah(String npm, String nama, String prodi, String email) throws SQLException {
        String sql = "INSERT INTO anggota (npm, nama, prodi, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, npm);
            ps.setString(2, nama);
            ps.setString(3, prodi);
            if (email == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, email);
            }
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    /** READ: menampilkan NPM, nama, dan prodi semua anggota, diurutkan berdasarkan NPM. */
    static int tampilkanSemua() throws SQLException {
        String sql = "SELECT npm, nama, prodi FROM anggota ORDER BY npm";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int jumlah = cetakTabel(rs, false);
            System.out.println("Total: " + jumlah + " anggota");
            return jumlah;
        }
    }

    /** READ dengan parameter: menampilkan anggota yang namanya mengandung kata tertentu. */
    static int cariNama(String kata) throws SQLException {
        String sql = "SELECT npm, nama, prodi, email FROM anggota WHERE nama LIKE ? ORDER BY npm";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int jumlah = cetakTabel(rs, true);
                System.out.println("Ditemukan: " + jumlah + " anggota");
                return jumlah;
            }
        }
    }

    /** UPDATE: mengubah email berdasarkan NPM, mencetak dan mengembalikan jumlah baris terpengaruh. */
    static int ubahEmail(String npm, String emailBaru) throws SQLException {
        String sql = "UPDATE anggota SET email = ? WHERE npm = ?";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (emailBaru == null) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, emailBaru);
            }
            ps.setString(2, npm);
            int baris = ps.executeUpdate();
            System.out.println("Email diubah, baris terpengaruh: " + baris);
            return baris;
        }
    }

    /** DELETE: menghapus anggota berdasarkan NPM, mencetak dan mengembalikan jumlah baris terpengaruh. */
    static int hapusNpm(String npm) throws SQLException {
        String sql = "DELETE FROM anggota WHERE npm = ?";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, npm);
            int baris = ps.executeUpdate();
            System.out.println("Anggota dihapus, baris terpengaruh: " + baris);
            return baris;
        }
    }

    // ------------------------------------------------------------------
    // Menu: input, validasi, dan pemanggilan method akses data
    // ------------------------------------------------------------------

    private static void menuTambah(Scanner in) throws SQLException {
        judulBagian("TAMBAH ANGGOTA BARU");
        String npm = baca(in, "NPM (10 digit)                  : ");
        if (!npmValid(npm)) {
            gagal("NPM harus terdiri dari tepat 10 digit angka.");
            return;
        }
        String nama = baca(in, "Nama                            : ");
        if (nama == null || nama.isEmpty() || nama.length() > 100) {
            gagal("Nama wajib diisi dan maksimal 100 karakter.");
            return;
        }
        String prodi = baca(in, "Prodi                           : ");
        if (prodi == null || prodi.isEmpty() || prodi.length() > 50) {
            gagal("Prodi wajib diisi dan maksimal 50 karakter.");
            return;
        }
        String email = bacaEmailOpsional(in, "Email (kosongkan jika tidak ada): ");
        if (email != null && !emailValid(email)) {
            gagal("Format email tidak valid (contoh: nama@contoh.com, maksimal 100 karakter).");
            return;
        }
        int id = tambah(npm, nama, prodi, email);
        berhasil("Anggota tersimpan dengan id " + id + ".");
    }

    private static void menuTampilkan() throws SQLException {
        judulBagian("DAFTAR SEMUA ANGGOTA");
        tampilkanSemua();
    }

    private static void menuCari(Scanner in) throws SQLException {
        judulBagian("CARI ANGGOTA BERDASARKAN NAMA");
        String kata = baca(in, "Kata yang dicari dalam nama: ");
        if (kata == null || kata.isEmpty()) {
            gagal("Kata pencarian tidak boleh kosong.");
            return;
        }
        int jumlah = cariNama(kata);
        if (jumlah == 0) {
            info("Tidak ada anggota yang namanya mengandung \"" + kata + "\".");
        }
    }

    private static void menuUbahEmail(Scanner in) throws SQLException {
        judulBagian("UBAH EMAIL ANGGOTA");
        String npm = baca(in, "NPM anggota (10 digit)                  : ");
        if (!npmValid(npm)) {
            gagal("NPM harus terdiri dari tepat 10 digit angka.");
            return;
        }
        String email = bacaEmailOpsional(in, "Email baru (kosongkan untuk menghapus)  : ");
        if (email != null && !emailValid(email)) {
            gagal("Format email tidak valid (contoh: nama@contoh.com, maksimal 100 karakter).");
            return;
        }
        int baris = ubahEmail(npm, email);
        if (baris > 0) {
            berhasil("Email anggota " + npm + " berhasil diperbarui.");
        } else {
            gagal("NPM " + npm + " tidak ditemukan. Tidak ada data yang berubah.");
        }
    }

    private static void menuHapus(Scanner in) throws SQLException {
        judulBagian("HAPUS ANGGOTA");
        String npm = baca(in, "NPM anggota yang akan dihapus (10 digit): ");
        if (!npmValid(npm)) {
            gagal("NPM harus terdiri dari tepat 10 digit angka.");
            return;
        }
        String jawab = baca(in, "Yakin menghapus anggota " + npm + "? (y/n): ");
        if (jawab == null || !jawab.equalsIgnoreCase("y")) {
            info("Penghapusan dibatalkan.");
            return;
        }
        int baris = hapusNpm(npm);
        if (baris > 0) {
            berhasil("Anggota " + npm + " berhasil dihapus.");
        } else {
            gagal("NPM " + npm + " tidak ditemukan. Tidak ada data yang dihapus.");
        }
    }

    /** Skenario otomatis sesuai modul: tambah anggota uji, cari, ubah email, lalu hapus kembali. */
    private static void menuDemo() throws SQLException {
        judulBagian("DEMO OTOMATIS (SESUAI MODUL)");
        System.out.println("1) Menambah anggota uji " + NPM_UJI);
        int id = tambah(NPM_UJI, "Anggota Uji", "Teknik Informatika", "uji@contoh.com");
        berhasil("Anggota uji tersimpan dengan id " + id + ".");
        try {
            System.out.println();
            System.out.println("2) Mencari nama \"uji\"");
            cariNama("uji");
            System.out.println();
            System.out.println("3) Mengubah email anggota uji");
            ubahEmail(NPM_UJI, "uji.baru@contoh.com");
            cariNama("uji");
        } finally {
            System.out.println();
            System.out.println("4) Menghapus kembali anggota uji");
            hapusNpm(NPM_UJI);
        }
        berhasil("Demo selesai. Data uji sudah dihapus.");
    }

    // ------------------------------------------------------------------
    // Validasi dan pembacaan input
    // ------------------------------------------------------------------

    private static boolean npmValid(String npm) {
        return npm != null && POLA_NPM.matcher(npm).matches();
    }

    private static boolean emailValid(String email) {
        return email.length() <= 100 && POLA_EMAIL.matcher(email).matches();
    }

    /** Membaca satu baris. Mengembalikan null jika input sudah habis. */
    private static String baca(Scanner in, String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            return null;
        }
        return in.nextLine().trim();
    }

    /** Membaca email; baris kosong berarti NULL di database. */
    private static String bacaEmailOpsional(Scanner in, String prompt) {
        String teks = baca(in, prompt);
        return (teks == null || teks.isEmpty()) ? null : teks;
    }

    // ------------------------------------------------------------------
    // Tampilan
    // ------------------------------------------------------------------

    private static void cetakHeader() {
        System.out.println("=".repeat(LEBAR));
        System.out.println("  SISTEM INFORMASI PERPUSTAKAAN - MANAJEMEN ANGGOTA");
        System.out.println("  PBO 2 Pertemuan 11 | Akses Database dengan JDBC");
        System.out.println("=".repeat(LEBAR));
    }

    private static void cetakMenu() {
        System.out.println();
        System.out.println("-".repeat(26) + " MENU UTAMA " + "-".repeat(26));
        System.out.println("  [1] Tambah anggota baru");
        System.out.println("  [2] Tampilkan semua anggota");
        System.out.println("  [3] Cari anggota berdasarkan nama");
        System.out.println("  [4] Ubah email anggota (berdasarkan NPM)");
        System.out.println("  [5] Hapus anggota (berdasarkan NPM)");
        System.out.println("  [6] Demo otomatis sesuai modul");
        System.out.println("  [0] Keluar");
        System.out.println("-".repeat(LEBAR));
    }

    private static void judulBagian(String judul) {
        System.out.println();
        System.out.println("=== " + judul + " ===");
    }

    private static void kembaliKeMenu(Scanner in) {
        System.out.println();
        System.out.print("Tekan Enter untuk kembali ke menu utama...");
        if (in.hasNextLine()) {
            in.nextLine();
        }
    }

    private static void berhasil(String pesan) {
        System.out.println("[BERHASIL] " + pesan);
    }

    private static void gagal(String pesan) {
        System.out.println("[GAGAL] " + pesan);
    }

    private static void info(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    /** Menerjemahkan exception menjadi pesan yang mudah dipahami. */
    private static void tampilkanKesalahan(Exception e) {
        if (e instanceof SQLException se) {
            String state = se.getSQLState();
            if (se.getErrorCode() == 1062) {
                gagal("NPM sudah terdaftar. Constraint UNIQUE pada kolom npm menolak data ganda.");
            } else if (se.getErrorCode() == 1451) {
                gagal("Anggota tidak dapat dihapus karena masih dipakai pada tabel peminjaman "
                        + "(constraint FOREIGN KEY).");
            } else if (state != null && state.startsWith("08")) {
                gagal("Tidak dapat terhubung ke MySQL. Pastikan MySQL di Laragon aktif "
                        + "(Start All) dan port 3306 benar.");
            } else {
                gagal("Kesalahan database: " + se.getMessage()
                        + " (kode " + se.getErrorCode() + ", SQLState " + state + ")");
            }
        } else {
            gagal(e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Tabel teks ASCII
    // ------------------------------------------------------------------

    /** Mencetak isi ResultSet sebagai tabel teks. ResultSet ditutup oleh pemanggil. */
    private static int cetakTabel(ResultSet rs, boolean denganEmail) throws SQLException {
        int[] lebar = denganEmail ? new int[] {10, 18, 18, 20} : new int[] {10, 26, 22};
        String[] judul = denganEmail
                ? new String[] {"NPM", "NAMA", "PRODI", "EMAIL"}
                : new String[] {"NPM", "NAMA", "PRODI"};

        System.out.println(pemisah(lebar));
        System.out.println(baris(lebar, judul));
        System.out.println(pemisah(lebar));
        int jumlah = 0;
        while (rs.next()) {
            if (denganEmail) {
                System.out.println(baris(lebar, rs.getString("npm"), rs.getString("nama"),
                        rs.getString("prodi"), rs.getString("email")));
            } else {
                System.out.println(baris(lebar, rs.getString("npm"), rs.getString("nama"),
                        rs.getString("prodi")));
            }
            jumlah++;
        }
        System.out.println(pemisah(lebar));
        return jumlah;
    }

    private static String pemisah(int[] lebar) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : lebar) {
            sb.append("-".repeat(w + 2)).append('+');
        }
        return sb.toString();
    }

    private static String baris(int[] lebar, String... sel) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < lebar.length; i++) {
            sb.append(' ').append(String.format("%-" + lebar[i] + "s", potong(sel[i], lebar[i])))
                    .append(" |");
        }
        return sb.toString();
    }

    /** Memotong teks yang terlalu panjang; nilai NULL ditampilkan sebagai tanda strip. */
    private static String potong(String teks, int maks) {
        if (teks == null) {
            return "-";
        }
        return teks.length() <= maks ? teks : teks.substring(0, maks - 2) + "..";
    }
}
