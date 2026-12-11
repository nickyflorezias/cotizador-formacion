package com.nicky.lab;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.vehiculo.Vehiculo;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

class CotizacionesMasivasTest {

    CotizacionesMasivas servicio = new CotizacionesMasivas();

    @Test
    void debeProcesarCienMilCotizacionesConLimitRate() {

        StepVerifier.create(
                        servicio.procesarConLimiteMemoria()
                )
                .expectNextCount(100_000)
                .verifyComplete();
    }

    @Test
    void debeProcesarTodasLasCotizacionesConBuffer() {

        StepVerifier.create(
                        servicio.procesarConBuffer()
                )
                .expectNextCount(100_000)
                .verifyComplete();
    }

    @Test
    void debeProcesarCotizacionesConDrop() {

        StepVerifier.create(
                        servicio.procesarConDrop()
                                .take(100)
                )
                .expectNextCount(100)
                .verifyComplete();
    }

    @Test
    void debePropagarTraceIdEnElContexto() {

        StepVerifier.create(
                        servicio.trazabilidad()
                )
                .expectNext(
                        "COT-2026-001 -> ABC123"
                )
                .expectNextCount(4)
                .verifyComplete();
    }

    @Test
    void debeEmitirCotizacionesDesdeElSink() {

        Sinks.Many<Cotizacion> sink =
                servicio.crearCanalCotizaciones();

        Cotizacion cotizacion =
                Cotizacion.inicial(
                        new Cliente(
                                "123456",
                                "Nicky",
                                LocalDate.of(1990, 1, 1)
                        ),
                        new Vehiculo(
                                "ABC123",
                                "Mazda",
                                2022,
                                new BigDecimal("60000000"),
                                false
                        ),
                        LocalDate.now(),
                        new BigDecimal("600000"),
                        1L
                );

        StepVerifier.create(
                        sink.asFlux()
                )
                .then(() ->
                        sink.tryEmitNext(cotizacion))
                .expectNext(cotizacion)
                .thenCancel()
                .verify();
    }


    @Test
    void debePropagarTraceId() {

        CotizacionesMasivas servicio =
                new CotizacionesMasivas();

        StepVerifier.create(
                        servicio.trazabilidad()
                )
                .expectNextCount(5)
                .verifyComplete();
    }

}