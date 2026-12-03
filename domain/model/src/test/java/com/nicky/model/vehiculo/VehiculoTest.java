package com.nicky.model.vehiculo;

import com.nicky.model.cliente.Cliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class VehiculoTest {

    @Test
    void creaVehiculoExitosamenteConCamposNormalizados() {
        Vehiculo vehiculo = new Vehiculo("  AAA123  ", "   test", 2010, new BigDecimal(25_000_000), true);
        assertEquals("AAA123", vehiculo.placa());
        assertEquals("test", vehiculo.marca());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC123456", "12345AB", "ABC-123", "AAA 456"})
    void rechazarPlacaConFormatoInvalido(String placa) {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> new Vehiculo(placa, "test", 2010, new BigDecimal(25_000_000), true));

        assertTrue(exception.getMessage().contains("placa"));
    }

    @Test
    void rechazaConAnioMenorAlAnioMinimo() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> new Vehiculo("  AAA123  ", "   test", 1900, new BigDecimal(25_000_000), true));

        assertTrue(exception.getMessage().contains("anio"));
    }
}
