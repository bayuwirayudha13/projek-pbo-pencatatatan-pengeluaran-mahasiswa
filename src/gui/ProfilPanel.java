
package gui;

import service.ManajerPIN;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.prefs.Preferences;

public class ProfilPanel extends JPanel {

    private JTextField inputNama;
    private JLabel labelNama;
    private JLabel avatar;

    private static final Color UNGU = UITheme.PRIMARY;
    private static final Color LATAR = UITheme.BG;
    private static final Color PUTIH = Color.WHITE;

    private static final Preferences PREFERENSI =
            Preferences.userNodeForPackage(ProfilPanel.class);

    private static final String KUNCI_NAMA = "nama_pengguna";

    public ProfilPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(LATAR);
        konten.setBorder(new EmptyBorder(0, 0, 12, 0));

        konten.add(buatHeaderProfil());
        konten.add(Box.createVerticalStrut(18));
        konten.add(buatBagianInformasi());
        konten.add(Box.createVerticalStrut(16));
        konten.add(buatBagianKeamanan());
        konten.add(Box.createVerticalStrut(16));
        konten.add(buatBagianTentang());

        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setViewportView(konten);

        add(scroll, BorderLayout.CENTER);
    }

    // ===================== HEADER PROFIL =====================

    private JPanel buatHeaderProfil() {
        JPanel panel = new JPanel(new BorderLayout(20, 0));
        panel.setBackground(PUTIH);
        panel.setBorder(new EmptyBorder(24, 26, 24, 26));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        String nama = ambilNama();

        avatar = new JLabel(
                ambilInisial(nama),
                SwingConstants.CENTER
        );
        avatar.setOpaque(true);
        avatar.setBackground(UITheme.PRIMARY_SOFT);
        avatar.setForeground(UNGU);
        avatar.setFont(UITheme.font(Font.BOLD, 30));
        avatar.setPreferredSize(new Dimension(72, 72));

        JPanel informasi = new JPanel();
        informasi.setOpaque(false);
        informasi.setLayout(new BoxLayout(informasi, BoxLayout.Y_AXIS));

        labelNama = UITheme.label(
                nama,
                UITheme.font(Font.BOLD, 21),
                UITheme.TEXT
        );

        JLabel deskripsi = UITheme.label(
                "Kelola informasi dan preferensi akunmu",
                UITheme.font(Font.PLAIN, 13),
                UITheme.TEXT_MUTED
        );

        informasi.add(Box.createVerticalGlue());
        informasi.add(labelNama);
        informasi.add(Box.createVerticalStrut(7));
        informasi.add(deskripsi);
        informasi.add(Box.createVerticalGlue());

        panel.add(avatar, BorderLayout.WEST);
        panel.add(informasi, BorderLayout.CENTER);

        return panel;
    }

    // ===================== INFORMASI PENGGUNA =====================

    private JPanel buatBagianInformasi() {
        JPanel panel = buatKartu("Informasi Pengguna");

        JLabel label = buatLabel("Nama Pengguna");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        inputNama = new JTextField(ambilNama());
        inputNama.setFont(UITheme.font(Font.PLAIN, 14));
        inputNama.setForeground(UITheme.TEXT);
        inputNama.setBackground(PUTIH);
        inputNama.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );
        inputNama.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );
        inputNama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton simpan = buatTombolUtama("Simpan Perubahan");
        simpan.setAlignmentX(Component.LEFT_ALIGNMENT);
        simpan.addActionListener(e -> simpanNama());

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        panel.add(inputNama);
        panel.add(Box.createVerticalStrut(14));
        panel.add(simpan);

        return panel;
    }

    private String ambilNama() {
        return PREFERENSI.get(
                KUNCI_NAMA,
                "Pengguna MySaku"
        );
    }

    private String ambilInisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "U";
        }

        return nama.trim()
                .substring(0, 1)
                .toUpperCase();
    }

    private void simpanNama() {
        String nama = inputNama.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama tidak boleh kosong.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        PREFERENSI.put(KUNCI_NAMA, nama);

        labelNama.setText(nama);
        avatar.setText(ambilInisial(nama));

        JOptionPane.showMessageDialog(
                this,
                "Nama berhasil diperbarui menjadi " + nama,
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ===================== KEAMANAN =====================

    private JPanel buatBagianKeamanan() {
        JPanel panel = buatKartu("Keamanan");

        panel.add(buatItem(
                "Ubah PIN",
                "Ganti PIN keamanan MySaku",
                "PIN"
        ));

        panel.add(Box.createVerticalStrut(10));

        panel.add(buatItem(
                "Kode Pemulihan",
                "Kelola kode untuk memulihkan PIN",
                "Aman"
        ));

        return panel;
    }

    // ===================== UBAH PIN =====================

    private void ubahPIN() {
        ManajerPIN manajerPIN = new ManajerPIN();

        try {
            JPasswordField inputLama = new JPasswordField();

            int hasil = JOptionPane.showConfirmDialog(
                    this,
                    inputLama,
                    "Masukkan PIN Lama",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                return;
            }

            char[] pinLama = inputLama.getPassword();

            boolean pinBenar;

            try {
                pinBenar = manajerPIN.verifikasiPIN(pinLama);
            } finally {
                Arrays.fill(pinLama, '\0');
            }

            if (!pinBenar) {
                JOptionPane.showMessageDialog(
                        this,
                        "PIN lama yang dimasukkan salah.",
                        "Gagal",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JPasswordField inputBaru = new JPasswordField();

            hasil = JOptionPane.showConfirmDialog(
                    this,
                    inputBaru,
                    "Masukkan PIN Baru (6 digit)",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                return;
            }

            char[] pinBaru = inputBaru.getPassword();

            if (!validasiPIN(pinBaru)) {
                Arrays.fill(pinBaru, '\0');

                JOptionPane.showMessageDialog(
                        this,
                        "PIN harus terdiri dari 6 angka.",
                        "PIN Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JPasswordField konfirmasi = new JPasswordField();

            hasil = JOptionPane.showConfirmDialog(
                    this,
                    konfirmasi,
                    "Konfirmasi PIN Baru",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                Arrays.fill(pinBaru, '\0');
                return;
            }

            char[] pinKonfirmasi = konfirmasi.getPassword();

            if (!Arrays.equals(pinBaru, pinKonfirmasi)) {
                Arrays.fill(pinBaru, '\0');
                Arrays.fill(pinKonfirmasi, '\0');

                JOptionPane.showMessageDialog(
                        this,
                        "Konfirmasi PIN tidak cocok.",
                        "Gagal",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try {
                manajerPIN.buatPIN(pinBaru);
            } finally {
                Arrays.fill(pinBaru, '\0');
                Arrays.fill(pinKonfirmasi, '\0');
            }

            JOptionPane.showMessageDialog(
                    this,
                    "PIN berhasil diperbarui.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException | GeneralSecurityException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengubah PIN: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ===================== KODE PEMULIHAN =====================

    private void kelolaKodePemulihan() {
        ManajerPIN manajerPIN = new ManajerPIN();

        Object[] pilihan = {
                "Buat / Perbarui Kode",
                "Pulihkan PIN",
                "Batal"
        };

        int hasil = JOptionPane.showOptionDialog(
                this,
                "Pilih tindakan yang ingin dilakukan.",
                "Kode Pemulihan",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                pilihan,
                pilihan[0]
        );

        try {
            if (hasil == 0) {
                buatKodePemulihan(manajerPIN);
            } else if (hasil == 1) {
                pulihkanPIN(manajerPIN);
            }
        } catch (IOException | GeneralSecurityException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void buatKodePemulihan(ManajerPIN manajerPIN)
            throws IOException, GeneralSecurityException {

        if (manajerPIN.sudahAdaKodePemulihan()) {
            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Membuat kode baru akan membuat kode lama tidak berlaku. Lanjutkan?",
                    "Perbarui Kode",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String kode = manajerPIN.buatKodePemulihan();

        JTextArea areaKode = new JTextArea(kode);
        areaKode.setEditable(false);
        areaKode.setFont(
                new Font("Monospaced", Font.BOLD, 20)
        );
        areaKode.setLineWrap(true);
        areaKode.setWrapStyleWord(true);
        areaKode.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        JOptionPane.showMessageDialog(
                this,
                new Object[]{
                        "Simpan kode pemulihan berikut di tempat aman.",
                        "Kode hanya ditampilkan saat dibuat.",
                        areaKode
                },
                "Kode Pemulihan Berhasil Dibuat",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void pulihkanPIN(ManajerPIN manajerPIN)
            throws IOException, GeneralSecurityException {

        if (!manajerPIN.sudahAdaKodePemulihan()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Kode pemulihan belum tersedia.",
                    "Informasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTextField inputKode = new JTextField();

        int hasil = JOptionPane.showConfirmDialog(
                this,
                inputKode,
                "Masukkan Kode Pemulihan",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String kode = inputKode.getText().trim();

        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Kode pemulihan tidak boleh kosong.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JPasswordField inputPIN = new JPasswordField();

        hasil = JOptionPane.showConfirmDialog(
                this,
                inputPIN,
                "Masukkan PIN Baru (6 digit)",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        char[] pinBaru = inputPIN.getPassword();

        if (!validasiPIN(pinBaru)) {
            Arrays.fill(pinBaru, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "PIN harus terdiri dari 6 angka.",
                    "PIN Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JPasswordField konfirmasi = new JPasswordField();

        hasil = JOptionPane.showConfirmDialog(
                this,
                konfirmasi,
                "Konfirmasi PIN Baru",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            Arrays.fill(pinBaru, '\0');
            return;
        }

        char[] pinKonfirmasi = konfirmasi.getPassword();

        if (!Arrays.equals(pinBaru, pinKonfirmasi)) {
            Arrays.fill(pinBaru, '\0');
            Arrays.fill(pinKonfirmasi, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Konfirmasi PIN tidak cocok.",
                    "Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean berhasil;

        try {
            berhasil = manajerPIN.pulihkanPIN(kode, pinBaru);
        } finally {
            Arrays.fill(pinBaru, '\0');
            Arrays.fill(pinKonfirmasi, '\0');
        }

        if (berhasil) {
            JOptionPane.showMessageDialog(
                    this,
                    "PIN berhasil dipulihkan. Kode pemulihan sudah tidak berlaku.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Kode pemulihan salah.",
                    "Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private boolean validasiPIN(char[] pin) {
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

    // ===================== TENTANG MYSAKU =====================

    private JPanel buatBagianTentang() {
        JPanel panel = buatKartu("Tentang MySaku");

        JLabel deskripsi = UITheme.label(
                "<html>MySaku merupakan aplikasi pencatatan "
                + "keuangan pribadi yang dirancang untuk membantu "
                + "mahasiswa mengelola pemasukan, pengeluaran, "
                + "anggaran, dan tabungan.</html>",
                UITheme.font(Font.PLAIN, 13),
                UITheme.TEXT_MUTED
        );

        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel versi = UITheme.label(
                "MySaku - Versi 1.0",
                UITheme.font(Font.BOLD, 12),
                UNGU
        );

        versi.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(deskripsi);
        panel.add(Box.createVerticalStrut(14));
        panel.add(versi);

        return panel;
    }

    // ===================== KOMPONEN TAMPILAN =====================

    private JPanel buatKartu(String judul) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PUTIH);
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));

        JLabel label = UITheme.label(
                judul,
                UITheme.font(Font.BOLD, 16),
                UITheme.PRIMARY_DARK
        );

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(18));

        return panel;
    }

    private JPanel buatItem(
            String judul,
            String deskripsi,
            String simbol
    ) {
        JPanel item = new JPanel(new BorderLayout(14, 0));
        item.setBackground(LATAR);
        item.setBorder(new EmptyBorder(13, 15, 13, 15));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel ikon = new JLabel(simbol, SwingConstants.CENTER);
        ikon.setOpaque(true);
        ikon.setBackground(UITheme.PRIMARY_SOFT);
        ikon.setForeground(UNGU);
        ikon.setFont(UITheme.font(Font.BOLD, 12));
        ikon.setPreferredSize(new Dimension(48, 42));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));

        JLabel nama = UITheme.label(
                judul,
                UITheme.font(Font.BOLD, 13),
                UITheme.TEXT
        );

        JLabel detail = UITheme.label(
                deskripsi,
                UITheme.font(Font.PLAIN, 12),
                UITheme.TEXT_MUTED
        );

        teks.add(Box.createVerticalGlue());
        teks.add(nama);
        teks.add(Box.createVerticalStrut(5));
        teks.add(detail);
        teks.add(Box.createVerticalGlue());

        JLabel panah = new JLabel("›");
        panah.setForeground(UNGU);
        panah.setFont(UITheme.font(Font.BOLD, 25));

        item.add(ikon, BorderLayout.WEST);
        item.add(teks, BorderLayout.CENTER);
        item.add(panah, BorderLayout.EAST);

        item.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e
                    ) {
                        if (judul.equals("Ubah PIN")) {
                            ubahPIN();
                        } else if (judul.equals("Kode Pemulihan")) {
                            kelolaKodePemulihan();
                        }
                    }
                }
        );

        return item;
    }

    private JLabel buatLabel(String teks) {
        return UITheme.label(
                teks,
                UITheme.font(Font.BOLD, 13),
                UITheme.TEXT
        );
    }

    private JButton buatTombolUtama(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(UITheme.font(Font.BOLD, 13));
        tombol.setForeground(PUTIH);
        tombol.setBackground(UNGU);
        tombol.setFocusPainted(false);
        tombol.setBorder(new EmptyBorder(11, 18, 11, 18));
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setMaximumSize(new Dimension(220, 42));

        return tombol;
    }
}
