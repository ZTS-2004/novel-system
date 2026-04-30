package com.novel.utils;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

public class BCryptTest {

    @Test
    public void testPasswordMatching() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Hash from database for author users
        String authorHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi";

        // Test if 123456 matches the hash (what author1 uses)
        assertTrue(encoder.matches("123456", authorHash), "123456 should match author hash");

        // Print the new hash for admin123
        System.out.println("admin123 hash: " + encoder.encode("admin123"));
        System.out.println("123456 hash: " + encoder.encode("123456"));
    }
}
