package com.nicky.model.aseguradora;

import com.nicky.model.Ejemplos;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.enums.Criterio;
import com.nicky.model.reglaRecargo.ReglaRecargo;
import com.nicky.model.vehiculo.Vehiculo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AseguradoraTest {

    @Test
    void debeCalcularPrimaBaseConLaTasaDeLaAseguradora() {

        Aseguradora aseguradora = new Aseguradora(
                1L,
                "Sura",
                new BigDecimal("0.05"),
                List.of()
        );

        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(
                2022,
                "100000000"
        );

        Cotizacion cotizacion =
                aseguradora.cotizar(
                        cliente,
                        vehiculo,
                        LocalDate.now());

        assertEquals(
                new BigDecimal("5000000.00"),
                cotizacion.primaBase()
        );
    }

    @Test
    void debeAsignarElIdDeLaAseguradoraALaCotizacion() {

        Aseguradora aseguradora = new Aseguradora(
                99L,
                "Sura",
                new BigDecimal("0.05"),
                List.of()
        );

        Cotizacion cotizacion =
                aseguradora.cotizar(
                        Ejemplos.clienteDeEdad(30),
                        Ejemplos.vehiculoNoBlindado(
                                2022,
                                "100000000"),
                        LocalDate.now());

        assertEquals(
                99L,
                cotizacion.aseguradoraId()
        );
    }

    @Test
    void debeAplicarLasReglasConfiguradas() {

        ReglaRecargo conductorJoven =
                new ReglaRecargo(
                        Criterio.CONDUCTOR_JOVEN,
                        new BigDecimal("25"),
                        new BigDecimal("0.15")
                );

        Aseguradora aseguradora = new Aseguradora(
                1L,
                "Sura",
                new BigDecimal("0.05"),
                List.of(conductorJoven)
        );

        Cotizacion cotizacion =
                aseguradora.cotizar(
                        Ejemplos.clienteDeEdad(20),
                        Ejemplos.vehiculoNoBlindado(
                                2022,
                                "100000000"),
                        LocalDate.now());

        assertEquals(
                1,
                cotizacion.ajustes().size()
        );

        assertEquals(
                "Conductor menor de 25 años",
                cotizacion.ajustes().getFirst().concepto()
        );
    }

    @Test
    void noDebeAplicarRecargosCuandoLasReglasNoSeCumplen() {

        ReglaRecargo conductorJoven =
                new ReglaRecargo(
                        Criterio.CONDUCTOR_JOVEN,
                        new BigDecimal("25"),
                        new BigDecimal("0.15")
                );

        Aseguradora aseguradora = new Aseguradora(
                1L,
                "Sura",
                new BigDecimal("0.05"),
                List.of(conductorJoven)
        );

        Cotizacion cotizacion =
                aseguradora.cotizar(
                        Ejemplos.clienteDeEdad(40),
                        Ejemplos.vehiculoNoBlindado(
                                2022,
                                "100000000"),
                        LocalDate.now());

        assertTrue(cotizacion.ajustes().isEmpty());
    }
}