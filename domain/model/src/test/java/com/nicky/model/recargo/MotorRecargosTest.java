package com.nicky.model.recargo;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.Cotizacion;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class MotorRecargosTest {

    @Test
    void debeRetornarLaMismaCotizacionCuandoNoHayReglas() {

        Cotizacion cotizacion = Ejemplos.cotizacion(30, 2022, "60000000", "1800000");

        Function<Cotizacion, Cotizacion> motor =
                MotorRecargos.componer(List.of());

        Cotizacion resultado = motor.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }

    @Test
    void debeAplicarUnaRegla() {

        List<String> ejecucion = new ArrayList<>();

        Function<Cotizacion, Cotizacion> regla1 = cotizacion -> {
            ejecucion.add(cotizacion.cliente().nombre());
            return cotizacion;
        };

        Function<Cotizacion, Cotizacion> motor =
                MotorRecargos.componer(
                        List.of(regla1));

        motor.apply(Ejemplos.cotizacion(30, 2022, "60000000", "1800000"));

        assertEquals(
                List.of("Ana Perez"),
                ejecucion);
    }
}