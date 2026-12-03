package com.nicky.model.recargo;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.Cotizacion;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class MotorRecargosTest {

    @Test
    void componer_aplicaTodasLasReglasEnOrden() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "100000001", "200000");

        Function<Cotizacion, Cotizacion> motor =
                MotorRecargos.componer(List.of(
                        Recargos.CONDUCTOR_JOVEN,
                        Recargos.VEHICULO_ANTIGUO
                ));

        Cotizacion resultado = motor.apply(cotizacion);

        assertEquals(2, resultado.ajustes().size());

        assertTrue(resultado.ajustes().stream()
                .anyMatch(a -> a.concepto().equals("Conductor menor de 25 años")));

        assertTrue(resultado.ajustes().stream()
                .anyMatch(a -> a.concepto().equals("Vehiculo con más de 10 años")));
    }

    @Test
    void componer_sinReglas_devuelveMismaCotizacion() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "100000001", "200000");

        Function<Cotizacion, Cotizacion> motor =
                MotorRecargos.componer(List.of());

        Cotizacion resultado = motor.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }

    @Test
    void estandar_aplicaTodasLasReglasConfiguradas() {
        Cotizacion cotizacion =
                Ejemplos.cotizacion(22, 2010, "100000001", "200000");

        Cotizacion resultado =
                MotorRecargos.estandar().apply(cotizacion);

        assertEquals(4, resultado.ajustes().size());

        assertTrue(resultado.ajustes().stream()
                .anyMatch(a -> a.concepto().equals("Conductor menor de 25 años")));

        assertTrue(resultado.ajustes().stream()
                .anyMatch(a -> a.concepto().equals("Vehiculo con más de 10 años")));

        assertTrue(resultado.ajustes().stream()
                .anyMatch(a -> a.concepto().equals("vehiculo de valor comercial alto")));

        assertTrue(resultado.ajustes().stream()
                .anyMatch(a -> a.concepto().equals("vehiculo blindado")));
    }
}
