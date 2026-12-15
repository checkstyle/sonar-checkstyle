package com.acme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppTest {
    @Test
    void testAppHasAGreeting() {
        App classUnderTest = new App("Hello");
        assertNotNull(classUnderTest.getGreeting(), "app should have a greeting");
    }
}