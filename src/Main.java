import gui.MySakuGUI;
import gui.DialogPIN;
import service.ManajerMySaku;

import javax.swing.*;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // PIN harus benar sebelum aplikasi dibuka
            if (!DialogPIN.tampilkan(null)) {
                System.exit(0);
                return;
            }

            ManajerMySaku manajer = new ManajerMySaku();

            try {
                manajer.muatDariFile();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal memuat data: " + e.getMessage(),
                        "Kesalahan Memuat Data",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            MySakuGUI aplikasi = new MySakuGUI(manajer);
            aplikasi.setVisible(true);
        });
    }
}
