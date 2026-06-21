package com.matheusilvadev.cii.auth;

import java.security.MessageDigest;

final class MessageDigestSupport {
    private MessageDigestSupport() {
    }

    static boolean constantTimeEquals(String left, String right) {
        return MessageDigest.isEqual(left.getBytes(), right.getBytes());
    }

    static boolean constantTimeEquals(byte[] left, byte[] right) {
        return MessageDigest.isEqual(left, right);
    }
}
