package service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

public class ManajerPIN {
    private static final Path FILE_PIN = Path.of("data", "pin.dat");
    private static final int ITERASI = 120000;
    private static final int PANJANG_HASH = 256;

    public boolean sudahAdaPIN() {
        return Files.exists(FILE_PIN);
    }

    public void buatPIN(char[] pin) throws IOException, GeneralSecurityException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = buatHash(pin, salt);

        Files.createDirectories(FILE_PIN.getParent());
        Files.write(FILE_PIN, List.of(
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
        ));
    }

    public boolean verifikasiPIN(char[] pin)
            throws IOException, GeneralSecurityException {
        if (!sudahAdaPIN()) {
            return false;
        }

        List<String> data = Files.readAllLines(FILE_PIN);
        if (data.size() < 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(data.get(0));
        byte[] hashTersimpan = Base64.getDecoder().decode(data.get(1));
        byte[] hashInput = buatHash(pin, salt);

        return java.security.MessageDigest.isEqual(
                hashTersimpan, hashInput
        );
    }

    private byte[] buatHash(char[] pin, byte[] salt)
            throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(
                pin, salt, ITERASI, PANJANG_HASH
        );

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
            );
            return factory.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
