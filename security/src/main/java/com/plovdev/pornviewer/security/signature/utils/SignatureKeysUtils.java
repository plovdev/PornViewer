package com.plovdev.pornviewer.security.signature.utils;

import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import com.plovdev.pornviewer.security.signature.SignatureUtils;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.EdECPoint;
import java.security.spec.EdECPublicKeySpec;
import java.security.spec.NamedParameterSpec;
import java.util.Arrays;

public final class SignatureKeysUtils {
    private SignatureKeysUtils() {
    }

    public static PublicKey getPublicKeyFromRaw(byte[] publicKey) {
        if (publicKey == null || publicKey.length != 32) {
            throw new IllegalArgumentException("Ed25519 public key must be 32 bytes");
        }

        try {
            boolean xOdd = (publicKey[publicKey.length - 1] & 0x80) != 0;
            publicKey[publicKey.length - 1] &= 0x7F;

            for (int i = 0; i < publicKey.length / 2; i++) {
                byte temp = publicKey[i];
                publicKey[i] = publicKey[publicKey.length - 1 - i];
                publicKey[publicKey.length - 1 - i] = temp;
            }

            BigInteger y = new BigInteger(1, publicKey);
            EdECPoint point = new EdECPoint(xOdd, y);
            EdECPublicKeySpec keySpec = new EdECPublicKeySpec(NamedParameterSpec.ED25519, point);

            KeyFactory keyFactory = KeyFactory.getInstance(SignatureUtils.ALGORITHM);
            return keyFactory.generatePublic(keySpec);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        } finally {
            Arrays.fill(publicKey, (byte) 0);
        }
    }
}