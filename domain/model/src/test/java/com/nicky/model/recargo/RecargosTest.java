package com.nicky.model.recargo;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.AjustePrima;
import com.nicky.model.cotizacion.Cotizacion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class RecargosTest {

    @Test
    void debeAplicarRecargoCuandoLaCondicionSeCumple() {

        Cotizacion cotizacion = Ejemplos.cotizacion(
                20,
                2022,
                "100000000",
                "3000000"
        );

        Function<Cotizacion, Cotizacion> regla =
                Recargos.recargoSi(
                        c -> true,
                        "Recargo prueba",
                        new BigDecimal("0.10")
                );

        Cotizacion resultado = regla.apply(cotizacion);

        assertEquals(1, resultado.ajustes().size());

        AjustePrima ajuste = resultado.ajustes().getFirst();

        assertEquals("Recargo prueba", ajuste.concepto());
        assertEquals(
                new BigDecimal("300000.00"),
                ajuste.monto()
        );
    }

    @Test
    void noDebeAplicarRecargoCuandoLaCondicionNoSeCumple() {

        Cotizacion cotizacion = Ejemplos.cotizacion(
                20,
                2022,
                "100000000",
                "3000000"
        );

        Function<Cotizacion, Cotizacion> regla =
                Recargos.recargoSi(
                        c -> false,
                        "Recargo prueba",
                        new BigDecimal("0.10")
                );

        Cotizacion resultado = regla.apply(cotizacion);

        assertEquals(cotizacion, resultado);
    }
}