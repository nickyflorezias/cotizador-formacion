package com.nicky.model.reglaRecargo;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.AjustePrima;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.enums.Criterio;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ReglaRecargoTest {

    @Test
    void debeConvertirLaReglaEnUnaFuncionDeRecargo() {

        ReglaRecargo regla = new ReglaRecargo(
                Criterio.CONDUCTOR_JOVEN,
                new BigDecimal("25"),
                new BigDecimal("0.15")
        );

        Cotizacion cotizacion =
                Ejemplos.cotizacion(
                        20,
                        2022,
                        "60000000",
                        "1000000"
                );

        Cotizacion resultado =
                regla.aFunction()
                        .apply(cotizacion);

        assertEquals(1, resultado.ajustes().size());

        AjustePrima ajuste =
                resultado.ajustes().getFirst();

        assertEquals(
                "Conductor menor de 25 años",
                ajuste.concepto()
        );

        assertEquals(
                new BigDecimal("150000.00"),
                ajuste.monto()
        );
    }

    @Test
    void noDebeAplicarRecargoCuandoLaCondicionNoSeCumple() {

        ReglaRecargo regla = new ReglaRecargo(
                Criterio.CONDUCTOR_JOVEN,
                new BigDecimal("25"),
                new BigDecimal("0.15")
        );

        Cotizacion cotizacion =
                Ejemplos.cotizacion(
                        40,
                        2022,
                        "60000000",
                        "1000000"
                );

        Cotizacion resultado =
                regla.aFunction()
                        .apply(cotizacion);

        assertEquals(
                cotizacion,
                resultado
        );
    }
}