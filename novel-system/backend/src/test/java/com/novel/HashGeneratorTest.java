package com.novel;

import com.novel.utils.PasswordEncoder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class HashGeneratorTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void generateHashes() {
        System.out.println("admin123=" + passwordEncoder.encode("admin123"));
        System.out.println("123456=" + passwordEncoder.encode("123456"));
    }
}
