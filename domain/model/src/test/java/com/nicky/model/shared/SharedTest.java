package com.nicky.model.shared;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class SharedTest {
    @Test
    void obligatorio_devuelveElValorCuandoExiste() {
        Assertions.assertThat(Precondiciones.obligatorio("x", "campo")).isEqualTo("x");
    }

    @Test
    void obligatorio_rechazaNull() {
        Assertions.assertThatThrownBy(() -> Precondiciones.obligatorio(null, "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("campo es obligatorio");
    }

    @Test
    void textoNoVacio_devuelveElValorStrippedCuandoExiste() {
        Assertions.assertThat(Precondiciones.textoNoVacio(" x ", "campo")).isEqualTo("x");
    }

    @Test
    void textoNoVacio_rechazaNull() {
        Assertions.assertThatThrownBy(() -> Precondiciones.textoNoVacio(null, "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("campo es obligatorio");
    }

    @Test
    void textoNoVacio_rechazaEmpty() {
        Assertions.assertThatThrownBy(() -> Precondiciones.textoNoVacio("", "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("campo es obligatorio");
    }

    @Test
    void positivo_devuelveElValorCuandoEsPositivo() {
        Assertions.assertThat(Precondiciones.positivo(new BigDecimal(12), "campo")).isEqualTo(new BigDecimal(12));
    }

    @Test
    void positivo_rechazaNegativos() {
        Assertions.assertThatThrownBy(() -> Precondiciones.positivo(new BigDecimal(-400), "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("campo debe ser mayor que 0");
    }

    @Test
    void redondear_redondeaADosDecimalesHalfUp() {
        Assertions.assertThat(Dinero.redondear(new BigDecimal("10.005"))).isEqualTo(new BigDecimal("10.01"));
        Assertions.assertThat(Dinero.redondear(new BigDecimal("10.004"))).isEqualTo(new BigDecimal("10.00"));
    }
}
