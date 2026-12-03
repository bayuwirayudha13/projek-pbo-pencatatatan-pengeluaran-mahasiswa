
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
                    "Terjadi kesalahan: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    // ===================== BUAT PIN PERTAMA KALI =====================

    private static boolean buatPIN(
            Component parent,
            ManajerPIN manajerPIN
    ) throws IOException, GeneralSecurityException {

        while (true) {
            JPasswordField input = new JPasswordField();

            int hasil = JOptionPane.showConfirmDialog(
                    parent,
                    input,
                    "Buat PIN MySaku (6 digit)",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (hasil != JOptionPane.OK_OPTION) {
                return false;
            }

            char[] pin = input.getPassword();

            if (!validasiPIN(pin)) {
                Arrays.fill(pin, '\0');

                JOptionPane.showMessageDialog(
                        parent,
                        "PIN harus terdiri dari 6 angka.",
                        "PIN Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            JPasswordField konfirmasi = new JPasswordField();

            hasil = JOptionPane.showConfirmDialog(
                    parent,
                    konfirmasi,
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
                        parent,
                        "PIN tidak sama. Silakan ulangi.",
                        "Konfirmasi Gagal",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            try {
                manajerPIN.buatPIN(pin);
            } finally {
                Arrays.fill(pin, '\0');
                Arrays.fill(pinKedua, '\0');
            }

            JOptionPane.showMessageDialog(
                    parent,
                    "PIN berhasil dibuat!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return true;
        }
    }

    // ===================== MASUK MENGGUNAKAN PIN =====================

    private static boolean masukkanPIN(
            Component parent,
            ManajerPIN manajerPIN
    ) throws IOException, GeneralSecurityException {

        int percobaan = 0;

        while (true) {
            JPasswordField input = new JPasswordField();

            Object[] komponen = {
                    "Masukkan PIN MySaku:",
                    input
            };

            Object[] pilihan = {
                    "Masuk",
                    "Lupa PIN?",
                    "Batal"
            };

            int hasil = JOptionPane.showOptionDialog(
                    parent,
                    komponen,
                    "Keamanan MySaku",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    pilihan,
                    pilihan[0]
            );

            if (hasil == 2 || hasil == JOptionPane.CLOSED_OPTION) {
                return false;
            }

            // Pengguna memilih lupa PIN
            if (hasil == 1) {
                boolean berhasil = pulihkanPIN(parent, manajerPIN);

                if (berhasil) {
                    return true;
                }

                continue;
            }

            if (hasil != 0) {
                continue;
            }

            char[] pin = input.getPassword();

            if (!validasiPIN(pin)) {
                Arrays.fill(pin, '\0');
                percobaan++;

                JOptionPane.showMessageDialog(
                        parent,
                        "PIN harus terdiri dari 6 angka.\n"
                        + "Sisa percobaan: " + Math.max(0, 3 - percobaan),
                        "PIN Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );

            } else {
                boolean benar;

                try {
                    benar = manajerPIN.verifikasiPIN(pin);
                } finally {
                    Arrays.fill(pin, '\0');
                }

                if (benar) {
                    return true;
                }

                percobaan++;

                JOptionPane.showMessageDialog(
                        parent,
                        "PIN salah. Sisa percobaan: "
                        + Math.max(0, 3 - percobaan),
                        "Akses Ditolak",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            // Setelah 3 kali salah, pengguna tetap bisa memulihkan PIN
            if (percobaan >= 3) {
                Object[] pilihanAkhir = {
                        "Lupa PIN?",
                        "Keluar"
                };

                int keputusan = JOptionPane.showOptionDialog(
                        parent,
                        "Anda sudah salah memasukkan PIN sebanyak 3 kali.\n"
                        + "Gunakan kode pemulihan jika Anda lupa PIN.",
                        "Akses Ditolak",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        pilihanAkhir,
                        pilihanAkhir[0]
                );

                if (keputusan == 0) {
                    boolean berhasil = pulihkanPIN(parent, manajerPIN);

                    if (berhasil) {
                        return true;
                    }

                    percobaan = 0;
                    continue;
                }

                return false;
            }
        }
    }

    // ===================== PEMULIHAN PIN =====================

    private static boolean pulihkanPIN(
            Component parent,
            ManajerPIN manajerPIN
    ) throws IOException, GeneralSecurityException {

        if (!manajerPIN.sudahAdaKodePemulihan()) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Kode pemulihan belum tersedia.\n"
                    + "Silakan hubungi pengelola aplikasi untuk bantuan.",
                    "Kode Tidak Tersedia",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        while (true) {
            JTextField inputKode = new JTextField();

            Object[] komponen = {
                    "Masukkan kode pemulihan MySaku:",
                    inputKode
            };

            Object[] pilihan = {
                    "Lanjutkan",
                    "Kembali"
            };

            int hasil = JOptionPane.showOptionDialog(
                    parent,
                    komponen,
                    "Pemulihan PIN",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    pilihan,
                    pilihan[0]
            );

            if (hasil != 0) {
                return false;
            }

            String kode = inputKode.getText().trim();

            if (kode.isEmpty()) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Kode pemulihan tidak boleh kosong.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            if (!manajerPIN.verifikasiKodePemulihan(kode)) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Kode pemulihan salah atau tidak valid.",
                        "Pemulihan Gagal",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            return buatPINBaru(parent, manajerPIN, kode);
        }
    }

    // ===================== MEMBUAT PIN BARU =====================

    private static boolean buatPINBaru(
            Component parent,
            ManajerPIN manajerPIN,
            String kode
    ) throws IOException, GeneralSecurityException {

        while (true) {
            JPasswordField inputPIN = new JPasswordField();

            int hasil = JOptionPane.showConfirmDialog(
                    parent,
                    inputPIN,
                    "Buat PIN Baru (6 digit)",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                return false;
            }

            char[] pinBaru = inputPIN.getPassword();

            if (!validasiPIN(pinBaru)) {
                Arrays.fill(pinBaru, '\0');

                JOptionPane.showMessageDialog(
                        parent,
                        "PIN harus terdiri dari 6 angka.",
                        "PIN Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            JPasswordField konfirmasi = new JPasswordField();

            hasil = JOptionPane.showConfirmDialog(
                    parent,
                    konfirmasi,
                    "Konfirmasi PIN Baru",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                Arrays.fill(pinBaru, '\0');
                return false;
            }

            char[] pinKedua = konfirmasi.getPassword();

            if (!Arrays.equals(pinBaru, pinKedua)) {
                Arrays.fill(pinBaru, '\0');
                Arrays.fill(pinKedua, '\0');

                JOptionPane.showMessageDialog(
                        parent,
                        "Konfirmasi PIN tidak cocok.",
                        "Gagal",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            boolean berhasil;

            try {
                berhasil = manajerPIN.pulihkanPIN(kode, pinBaru);
            } finally {
                Arrays.fill(pinBaru, '\0');
                Arrays.fill(pinKedua, '\0');
            }

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        parent,
                        "PIN berhasil dipulihkan!\n"
                        + "Silakan gunakan PIN baru untuk masuk.",
                        "Pemulihan Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return true;
            }

            JOptionPane.showMessageDialog(
                    parent,
                    "Kode pemulihan sudah tidak berlaku.",
                    "Pemulihan Gagal",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }
    }

    // ===================== VALIDASI PIN =====================

    private static boolean validasiPIN(char[] pin) {
        if (pin.length != 6) {
            return false;
        }

        for (char angka : pin) {
            if (angka < '0' || angka > '9') {
                return false;
            }
        }

        return true;
    }
}
