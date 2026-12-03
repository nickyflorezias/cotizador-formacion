package com.nicky.model.recargo;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.Cotizacion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class RecargosTest {

    @Test
    void recargoSi_devuelveMismaCotizacionSiNoCumpleCondicion() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2016, "260000000", "200000");

        Predicate<Cotizacion> condicion = c -> false;

        Function<Cotizacion, Cotizacion> regla =
                Recargos.recargoSi(
                        condicion,
                        "Sin concepto",
                        new BigDecimal("0.10")
                );

        Cotizacion resultado = regla.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }

    @Test
    void vehiculoAntiguo_agregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "260000000", "200000");

        Cotizacion resultado =
                Recargos.VEHICULO_ANTIGUO.apply(cotizacion);

        assertTrue(
                resultado.ajustes().stream()
                        .anyMatch(a ->
                                a.concepto().equals("Vehiculo con más de 10 años"))
        );
    }

    @Test
    void vehiculoAntiguo_noAgregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2022, "260000000", "200000");

        Cotizacion resultado =
                Recargos.VEHICULO_ANTIGUO.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }

    @Test
    void conductorJoven_agregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "100000001", "200000");

        Cotizacion resultado =
                Recargos.CONDUCTOR_JOVEN.apply(cotizacion);

        assertTrue(
                resultado.ajustes().stream()
                        .anyMatch(a ->
                                a.concepto().equals("Conductor menor de 25 años"))
        );
    }

    @Test
    void conductorMayor_noAgregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(30, 2010, "100000001", "200000");

        Cotizacion resultado =
                Recargos.CONDUCTOR_JOVEN.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }

    @Test
    void valorAlto_agregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "100000001", "200000");

        Cotizacion resultado =
                Recargos.VALOR_ALTO.apply(cotizacion);

        assertTrue(
                resultado.ajustes().stream()
                        .anyMatch(a ->
                                a.concepto().equals("vehiculo de valor comercial alto"))
        );
    }

    @Test
    void valorBajo_noAgregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "50000000", "200000");

        Cotizacion resultado =
                Recargos.VALOR_ALTO.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }

    @Test
    void vehiculoBlindado_agregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "100000001", "200000");

        Cotizacion resultado =
                Recargos.VEHICULO_BLINDADO.apply(cotizacion);

        assertTrue(
                resultado.ajustes().stream()
                        .anyMatch(a ->
                                a.concepto().equals("vehiculo blindado"))
        );
    }

    @Test
    void vehiculoNoBlindado_noAgregaRecargo() {
        Cotizacion cotizacion =
                Ejemplos.cotizacionNoBlindado(
                        22,
                        2010,
                        "100000001",
                        "200000"
                );

        Cotizacion resultado =
                Recargos.VEHICULO_BLINDADO.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }
}