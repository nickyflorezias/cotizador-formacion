package com.nicky.model.enums;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.Cotizacion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CriterioTest {

    @Test
    void debeRetornarTrueCuandoVehiculoSuperaLaAntiguedad() {

        Cotizacion cotizacion =
                Ejemplos.cotizacion(
                        30,
                        2000,
                        "60000000",
                        "1000000"
                );

        boolean resultado = Criterio.VEHICULO_ANTIGUO
                .condicion(new BigDecimal("20"))
                .test(cotizacion);

        assertTrue(resultado);
    }

    @Test
    void debeRetornarTrueCuandoVehiculoSuperaElValorAlto() {

        Cotizacion cotizacion =
                Ejemplos.cotizacion(
                        30,
                        2000,
                        "60000000",
                        "1000000"
                );

        boolean resultado = Criterio.VALOR_ALTO
                .condicion(new BigDecimal("40000000"))
                .test(cotizacion);

        assertTrue(resultado);
    }

    @Test
    void debeRetornarFalseCuandoVehiculoNoSuperaElValorAlto() {

        Cotizacion cotizacion =
                Ejemplos.cotizacion(
                        30,
                        2000,
                        "60000000",
                        "1000000"
                );

        boolean resultado = Criterio.VALOR_ALTO
                .condicion(new BigDecimal("70000000"))
                .test(cotizacion);

        assertTrue(!resultado);
    }

    @Test
    void debeRetornarFalseCuandoVehiculoNoSuperaLaAntiguedad() {

        Cotizacion cotizacion =
                Ejemplos.cotizacion(
                        30,
                        LocalDate.now().getYear() - 5,
                        "60000000",
                        "1000000"
                );

        boolean resultado = Criterio.VEHICULO_ANTIGUO
                .condicion(new BigDecimal("20"))
                .test(cotizacion);

        assertFalse(resultado);
    }
}