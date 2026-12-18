package com.plovdev.pornviewer.security.signature;

import com.plovdev.pornviewer.security.exceptions.SignatureVerifyingException;
import com.plovdev.pornviewer.security.signature.utils.SignatureKeysUtils;
import org.jspecify.annotations.NonNull;

import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;

public final class SignatureUtils {
    public static final String ALGORITHM = "Ed25519";

    private SignatureUtils() {
    }

    public static boolean verifyData(byte[] publicKey, byte[] data, byte[] signBytes) {
        try {
            Signature signature = prepareSignature(publicKey);
            signature.update(data);
            return signature.verify(signBytes);
        } catch (Exception e) {
            throw new SignatureVerifyingException(e);
        }
    }

    public static boolean verifyData(byte[] publicKey, ByteBuffer data, byte[] signBytes) {
        try {
            Signature signature = prepareSignature(publicKey);
            signature.update(data);
            return signature.verify(signBytes);
        } catch (Exception e) {
            throw new SignatureVerifyingException(e);
        }
    }

    private static @NonNull Signature prepareSignature(byte[] publicKey) throws NoSuchAlgorithmException, InvalidKeyException {
        Signature signature = Signature.getInstance(ALGORITHM);
        signature.initVerify(SignatureKeysUtils.getPublicKeyFromRaw(publicKey));

        return signature;
    }
}