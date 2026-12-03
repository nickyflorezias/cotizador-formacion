package com.nicky.model.cliente;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    private static final LocalDate NACIMIENTO = LocalDate.of(2004, 5, 10);

    @Test
    void creaClienteExitosamenteConCamposNormalizados() {
        Cliente cliente = new Cliente(" 1013456999 ", "   Ana Doe  ", NACIMIENTO);
        assertEquals("1013456999", cliente.cedula());
        assertEquals("Ana Doe", cliente.nombre());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "12345678901", "abc123", "123-456"})
    void rechazarCedulaConFormatoInvalido(String cedula) {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> new Cliente(cedula, "Jhon doe", NACIMIENTO));

        assertTrue(exception.getMessage().contains("cedula"));
    }

    @Test
    void edadEn_devuelveLaEdadEnAnios() {
        Cliente cliente = new Cliente(" 1013456999 ", "   Ana Doe  ", NACIMIENTO);
        assertEquals(22, cliente.edadEn(LocalDate.now()));
    }
}
