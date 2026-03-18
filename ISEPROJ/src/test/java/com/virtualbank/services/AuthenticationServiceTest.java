package com.virtualbank.services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    @Test
    void hashPin_generatesConsistentHash() {
        String hash1 = AuthenticationService.hashPin("1234");
        String hash2 = AuthenticationService.hashPin("1234");

        assertEquals(hash1, hash2);
        assertNotEquals("1234", hash1);
    }
}
