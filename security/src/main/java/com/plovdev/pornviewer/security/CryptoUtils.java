package com.plovdev.pornviewer.security;

import com.plovdev.pornviewer.security.dto.PVSecretKeySpec;
import com.plovdev.pornviewer.services.CharsUtils;
import com.plovdev.pornviewer.services.NumberUtils;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import javax.crypto.KDF;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.HKDFParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Arrays;

public class CryptoUtils {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    public static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final String KDF_ALGORITHM = "HKDF-SHA256";
    public static final String CIPHER_ALGORITHM = "ChaCha20-Poly1305/None/NoPadding";

    public static final int ITERATIONS = 310_000;
    public static final int KEY_LENGTH = 256;
    public static final int KEY_LENGTH_BYTES = 32;
    public static final int SALT_LENGTH = 16;
    public static final int CHACHA20_NONCE_LENGTH = 12;
    public static final int BASE_NONCE_LENGTH = 8;

    public static @NonNull PVSecretKeySpec secretKeyFromRawPassword(byte[] password, byte[] salt) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        if ((password == null || password.length == 0) || salt == null || salt.length != 16) {
            throw new IllegalArgumentException("Password or salt is empty");
        }

        try {
            KDF kdf = KDF.getInstance(KDF_ALGORITHM);
            byte[] key = kdf.deriveData(HKDFParameterSpec.ofExtract().addIKM(password).addSalt(salt).thenExpand(null, KEY_LENGTH_BYTES));
            PVSecretKeySpec result = new PVSecretKeySpec(key);
            Arrays.fill(key, (byte) 0);
            return result;
        } finally {
            Arrays.fill(password, (byte) 0);
        }
    }

    public static @NonNull PVSecretKeySpec secretKeyFromPin(byte[] pin, byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        if ((pin == null || pin.length == 0) || salt == null || salt.length != 16) {
            throw new IllegalArgumentException("PIN or salt is empty");
        }

        char[] pinChars = CharsUtils.bytesToCharsUTF_16LE(pin);
        try {
            KeySpec spec = new PBEKeySpec(pinChars, salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            byte[] key = factory.generateSecret(spec).getEncoded();
            PVSecretKeySpec result = new PVSecretKeySpec(key);
            Arrays.fill(key, (byte) 0);

            return result;
        } finally {
            Arrays.fill(pin, (byte) 0);
            Arrays.fill(pinChars, '\u0000');
        }
    }

    public static @NonNull IvParameterSpec createParameterSpecFromBaseNonce(long counter, byte @NonNull [] baseNonce) {
        if (baseNonce.length != BASE_NONCE_LENGTH) {
            throw new IllegalArgumentException("Illegal base nonce length! Make sure that nonce length is 8 byte!");
        }

        byte[] fullNonce = new byte[CHACHA20_NONCE_LENGTH];
        byte[] counterNonce = NumberUtils.intToBytes((int) counter);
        System.arraycopy(baseNonce, 0, fullNonce, 0, baseNonce.length);
        System.arraycopy(counterNonce, 0, fullNonce, BASE_NONCE_LENGTH, counterNonce.length);

        return createParameterSpecFromNonce(fullNonce);
    }

    @Contract("_ -> new")
    public static @NonNull IvParameterSpec createParameterSpecFromNonce(byte @NonNull [] nonce) {
        if (nonce.length != CHACHA20_NONCE_LENGTH) {
            throw new IllegalArgumentException("Illegal nonce length! Make sure that nonce length is 12 byte!");
        }
        return new IvParameterSpec(nonce);
    }

    public static void fillRandomBytes(byte[] toWrite) {
        SECURE_RANDOM.nextBytes(toWrite);
    }
}