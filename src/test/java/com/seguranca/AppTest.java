package com.seguranca;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    @Test
    void devePermitirAcessoComChaveCorreta() {
        assertTrue(App.isAuthorized("segredo-123", "segredo-123"));
    }

    @Test
    void deveNegarAcessoSemChaveOuIncorreta() {
        assertFalse(App.isAuthorized("", "segredo-123"));
        assertFalse(App.isAuthorized("errada", "segredo-123"));
        assertFalse(App.isAuthorized("segredo-123", ""));
    }
}
