package com.infinitaderiva.test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BibliotecaApiApplicationTests {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Test
    void contextLoads() {
        assertNotNull(dbUrl);
        assertTrue(dbUrl.contains("test"), "El perfil de test debe apuntar a una base de prueba");
    }
}