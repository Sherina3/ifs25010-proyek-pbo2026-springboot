package org.delcom.ifs25010springboot.adapter.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BcryptHasherTest {
    @Test void hashDanPemeriksaanPassword() {
        var hasher = new BcryptHasher();
        String encoded = hasher.hash("password-yang-kuat");
        assertNotEquals("password-yang-kuat", encoded);
        assertTrue(hasher.matches("password-yang-kuat", encoded));
        assertFalse(hasher.matches("password-salah", encoded));
    }
}
