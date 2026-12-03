
package service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import java.util.Base64;
import java.util.List;
import java.util.Locale;

public class ManajerPIN {

    // ===================== KONFIGURASI =====================

    private static final Path FILE_PIN =
            Path.of("data", "pin.dat");

    private static final Path FILE_PEMULIHAN =
            Path.of("data", "recovery.dat");

    private static final int ITERASI = 120000;
    private static final int PANJANG_HASH = 256;

    private static final String KARAKTER_KODE =
            "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";

    private final SecureRandom random = new SecureRandom();

    // ===================== PENGELOLAAN PIN =====================

    // Memeriksa apakah PIN sudah dibuat
    public boolean sudahAdaPIN() {
        return Files.exists(FILE_PIN);
    }

    // Membuat atau memperbarui PIN
    public void buatPIN(char[] pin)
            throws IOException, GeneralSecurityException {

        byte[] salt = new byte[16];
        random.nextBytes(salt);

        byte[] hash = buatHash(pin, salt);

        Files.createDirectories(FILE_PIN.getParent());

        Files.write(FILE_PIN, List.of(
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
        ));
    }

    // Memverifikasi PIN
    public boolean verifikasiPIN(char[] pin)
            throws IOException, GeneralSecurityException {

        if (!sudahAdaPIN()) {
            return false;
        }

        List<String> data = Files.readAllLines(FILE_PIN);

        if (data.size() < 2) {
            return false;
        }

        byte[] salt =
                Base64.getDecoder().decode(data.get(0));

        byte[] hashTersimpan =
                Base64.getDecoder().decode(data.get(1));

        byte[] hashInput = buatHash(pin, salt);

        return MessageDigest.isEqual(
                hashTersimpan,
                hashInput
        );
    }

    // ===================== KODE PEMULIHAN =====================

    // Memeriksa apakah kode pemulihan sudah tersedia
    public boolean sudahAdaKodePemulihan() {
        return Files.exists(FILE_PEMULIHAN);
    }

    // Membuat kode pemulihan baru
    public String buatKodePemulihan()
            throws IOException, GeneralSecurityException {

        StringBuilder kode = new StringBuilder();

        // Membuat kode sepanjang 16 karakter
        for (int i = 0; i < 16; i++) {

            // Memberikan tanda hubung setiap 4 karakter
            if (i > 0 && i % 4 == 0) {
                kode.append("-");
            }

            int indeks = random.nextInt(
                    KARAKTER_KODE.length()
            );

            kode.append(
                    KARAKTER_KODE.charAt(indeks)
            );
        }

        String kodeAsli = kode.toString();

        // Normalisasi kode sebelum proses hashing
        String kodeBersih = normalisasiKode(kodeAsli);

        byte[] salt = new byte[16];
        random.nextBytes(salt);

        byte[] hash = buatHash(
                kodeBersih.toCharArray(),
                salt
        );

        Files.createDirectories(
                FILE_PEMULIHAN.getParent()
        );

        Files.write(FILE_PEMULIHAN, List.of(
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
        ));

        // Kode asli hanya dikembalikan untuk ditampilkan sekali
        return kodeAsli;
    }

    // Menyamakan format kode sebelum diverifikasi
    private String normalisasiKode(String kode) {

        if (kode == null) {
            return "";
        }

        return kode
                .replace("-", "")
                .replace(" ", "")
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    // Memverifikasi kode pemulihan
    public boolean verifikasiKodePemulihan(String kode)
            throws IOException, GeneralSecurityException {

        if (!sudahAdaKodePemulihan()) {
            return false;
        }

        if (kode == null || kode.trim().isEmpty()) {
            return false;
        }

        List<String> data =
                Files.readAllLines(FILE_PEMULIHAN);

        if (data.size() < 2) {
            return false;
        }

        // Normalisasi dengan aturan yang sama saat pembuatan
        String kodeBersih = normalisasiKode(kode);

        // Memastikan panjang kode sesuai
        if (kodeBersih.length() != 16) {
            return false;
        }

        byte[] salt =
                Base64.getDecoder().decode(data.get(0));

        byte[] hashTersimpan =
                Base64.getDecoder().decode(data.get(1));

        byte[] hashInput = buatHash(
                kodeBersih.toCharArray(),
                salt
        );

        return MessageDigest.isEqual(
                hashTersimpan,
                hashInput
        );
    }

    // Memulihkan PIN menggunakan kode pemulihan
    public boolean pulihkanPIN(
            String kode,
            char[] pinBaru
    ) throws IOException, GeneralSecurityException {

        // Periksa kode pemulihan terlebih dahulu
        if (!verifikasiKodePemulihan(kode)) {
            return false;
        }

        // Simpan PIN baru
        buatPIN(pinBaru);

        // Hapus kode agar tidak dapat digunakan kembali
        Files.deleteIfExists(FILE_PEMULIHAN);

        return true;
    }

    // ===================== PROSES HASHING =====================

    // Menghasilkan hash menggunakan PBKDF2
    private byte[] buatHash(
            char[] nilai,
            byte[] salt
    ) throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
                nilai,
                salt,
                ITERASI,
                PANJANG_HASH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory
                    .generateSecret(spec)
                    .getEncoded();

        } finally {
            spec.clearPassword();
        }
    }
}
