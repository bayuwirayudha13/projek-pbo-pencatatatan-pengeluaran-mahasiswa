package gui;

import service.ManajerPIN;

import javax.swing.*;
import java.awt.*;
import java.security.GeneralSecurityException;
import java.io.IOException;
import java.util.Arrays;

public class DialogPIN {

    public static boolean tampilkan(Component parent) {
        ManajerPIN manajerPIN = new ManajerPIN();

        try {
            if (!manajerPIN.sudahAdaPIN()) {
                return buatPIN(parent, manajerPIN);
            }

            return masukkanPIN(parent, manajerPIN);

        } catch (IOException | GeneralSecurityException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Terjadi kesalahan pada PIN: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    private static boolean buatPIN(Component parent, ManajerPIN manajerPIN)
            throws IOException, GeneralSecurityException {

        while (true) {
            JPasswordField input = new JPasswordField();

            int hasil = JOptionPane.showConfirmDialog(
                    parent, input,
                    "Buat PIN MySaku (6 digit)",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (hasil != JOptionPane.OK_OPTION) return false;

            char[] pin = input.getPassword();

            if (!validasiPIN(pin)) {
                Arrays.fill(pin, '\0');
                JOptionPane.showMessageDialog(
                        parent, "PIN harus terdiri dari 6 angka.",
                        "PIN Tidak Valid", JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            JPasswordField konfirmasi = new JPasswordField();

            hasil = JOptionPane.showConfirmDialog(
                    parent, konfirmasi,
                    "Konfirmasi PIN MySaku",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (hasil != JOptionPane.OK_OPTION) {
                Arrays.fill(pin, '\0');
                return false;
            }

            char[] pinKedua = konfirmasi.getPassword();

            if (!Arrays.equals(pin, pinKedua)) {
                Arrays.fill(pin, '\0');
                Arrays.fill(pinKedua, '\0');
                JOptionPane.showMessageDialog(
                        parent, "PIN tidak sama. Silakan ulangi.",
                        "Konfirmasi Gagal", JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            manajerPIN.buatPIN(pin);
            Arrays.fill(pin, '\0');
            Arrays.fill(pinKedua, '\0');

            JOptionPane.showMessageDialog(
                    parent, "PIN berhasil dibuat!",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE
            );
            return true;
        }
    }

    private static boolean masukkanPIN(Component parent, ManajerPIN manajerPIN)
            throws IOException, GeneralSecurityException {

        int percobaan = 0;

        while (percobaan < 3) {
            JPasswordField input = new JPasswordField();

            int hasil = JOptionPane.showConfirmDialog(
                    parent, input,
                    "Masukkan PIN MySaku",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (hasil != JOptionPane.OK_OPTION) return false;

            char[] pin = input.getPassword();

            if (!validasiPIN(pin)) {
                Arrays.fill(pin, '\0');
                percobaan++;
                continue;
            }

            boolean benar = manajerPIN.verifikasiPIN(pin);
            Arrays.fill(pin, '\0');

            if (benar) return true;

            percobaan++;

            JOptionPane.showMessageDialog(
                    parent,
                    "PIN salah. Sisa percobaan: " + (3 - percobaan),
                    "Akses Ditolak", JOptionPane.WARNING_MESSAGE
            );
        }

        JOptionPane.showMessageDialog(
                parent, "Terlalu banyak percobaan. Aplikasi ditutup.",
                "Akses Ditolak", JOptionPane.ERROR_MESSAGE
        );
        return false;
    }

    private static boolean validasiPIN(char[] pin) {
        if (pin.length != 6) return false;

        for (char angka : pin) {
            if (!Character.isDigit(angka)) return false;
        }

        return true;
    }
}
