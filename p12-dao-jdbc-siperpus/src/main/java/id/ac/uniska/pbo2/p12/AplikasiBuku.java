package id.ac.uniska.pbo2.p12;

import com.formdev.flatlaf.FlatLightLaf;
import id.ac.uniska.pbo2.p12.controller.BukuController;
import id.ac.uniska.pbo2.p12.dao.BukuDao;
import id.ac.uniska.pbo2.p12.dao.jdbc.BukuDaoJdbc;
import id.ac.uniska.pbo2.p12.view.JendelaBuku;
import javax.swing.SwingUtilities;

/**
 * Titik awal aplikasi. Perbedaan dengan Pertemuan 10 hanya baris pembuatan DAO (BukuDaoMemori
 * diganti BukuDaoJdbc) dan keterangan MySQL pada judul jendela, sedangkan view dan controller
 * tetap sama.
 */
public class AplikasiBuku {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            BukuDao dao = new BukuDaoJdbc();
            JendelaBuku jendela = new JendelaBuku("SiPerpus: Data Buku (MySQL)");
            new BukuController(dao, jendela.getBukuPanel());
            jendela.setVisible(true);
        });
    }
}
