package com.nicky.lab;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.vehiculo.Vehiculo;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.util.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

public class CotizacionesMasivas {

    public Flux<Cotizacion> generarLote() {
        return Flux.range(1, 100_000)
                .map(this::crearCotizacion)
                .checkpoint("Generacion de cotizaciones");
    }

    public Flux<Cotizacion> procesarConLimiteMemoria() {
        return generarLote()
                .limitRate(100)
                .checkpoint("Procesamiento masivo");
    }

    public Flux<Cotizacion> procesarConBuffer() {
        return generarLote()
                .onBackpressureBuffer(1_000)
                .checkpoint("Buffer de cotizaciones");
    }

    public Flux<Cotizacion> procesarConDrop() {

        AtomicInteger descartadas = new AtomicInteger();

        return generarLote()
                .onBackpressureDrop(c -> {
                    descartadas.incrementAndGet();
                    System.out.println("Cotización descartada: " + c.cliente().cedula());
                });
    }

    public Flux<String> trazabilidad() {

        return generarLote()
                .take(5)
                .flatMap(c ->
                        Mono.deferContextual(
                                ctx -> Mono.just(
                                        ctx.get("traceId")
                                                + " -> "
                                                + c.vehiculo().placa()
                                )
                        )
                )
                .contextWrite(
                        Context.of(
                                "traceId",
                                "COT-2026-001"
                        )
                );
    }

    public Sinks.Many<Cotizacion> crearCanalCotizaciones() {

        Sinks.Many<Cotizacion> sink =
                Sinks.many()
                        .multicast()
                        .onBackpressureBuffer();

        sink.asFlux()
                .subscribe(c ->
                        System.out.println(
                                "Recibida cotización "
                                        + c.aseguradoraId()));

        return sink;
    }

    private Cotizacion crearCotizacion(int numero) {

        String cedula = String.format("%06d", numero);

        return Cotizacion.inicial(
                new Cliente(
                        cedula,
                        "Cliente " + numero,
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
    }
}