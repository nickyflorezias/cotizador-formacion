package com.nicky.cotizacion;

import com.nicky.gateway.TarifadorPort;
import com.nicky.model.aseguradora.Aseguradora;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.enums.Criterio;
import com.nicky.model.reglaRecargo.ReglaRecargo;
import com.nicky.model.vehiculo.Vehiculo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class TarifarioAdapter implements TarifadorPort {

    private final Aseguradora sura;
    private final Aseguradora bolivar;
    private final Aseguradora mundial;

    public TarifarioAdapter() {
        this.sura = new Aseguradora(
                1L, "Sura", new BigDecimal("0.03"), List.of(
                new ReglaRecargo(Criterio.CONDUCTOR_JOVEN, new BigDecimal("22"), new BigDecimal("0.15")),
                new ReglaRecargo(Criterio.VALOR_ALTO, new BigDecimal("100000000"), new BigDecimal("0.05"))
        )
        );

        this.bolivar = new Aseguradora(
                2L, "Bolivar", new BigDecimal("0.10"), List.of(
                new ReglaRecargo(Criterio.CONDUCTOR_JOVEN, new BigDecimal("22"), new BigDecimal("0.2")),
                new ReglaRecargo(Criterio.VALOR_ALTO, new BigDecimal("200000000"), new BigDecimal("0.05"))
        )
        );

        this.mundial = new Aseguradora(
                3L, "Mundial", new BigDecimal("0.03"), List.of(
                new ReglaRecargo(Criterio.CONDUCTOR_JOVEN, new BigDecimal("25"), new BigDecimal("0.15")),
                new ReglaRecargo(Criterio.VALOR_ALTO, new BigDecimal("10000000"), new BigDecimal("0.1"))
        )
        );
    }

    @Override
    public Flux<Cotizacion> cotizarTodas(Cliente cliente, Vehiculo vehiculo, LocalDate fecha) {
        Mono<Cotizacion> suraMono = cotizarConRetry(sura, cliente, vehiculo, fecha);
        Mono<Cotizacion> bolivarMono = cotizarConRetry(bolivar, cliente, vehiculo, fecha);
        Mono<Cotizacion> mundialMono = cotizarConRetry(mundial, cliente, vehiculo, fecha);
        return Flux.merge(suraMono, bolivarMono, mundialMono);
    }

    private Mono<Cotizacion> cotizarConRetry(
            Aseguradora aseguradora,
            Cliente cliente,
            Vehiculo vehiculo,
            LocalDate fecha) {

        return Mono.fromSupplier(() -> {

                    if (ThreadLocalRandom.current().nextDouble() < 0.3) {
                        throw new RuntimeException(
                                "Tarificador " + aseguradora.nombre() + " no disponible");
                    }

                    return aseguradora.cotizar(cliente, vehiculo, fecha);
                })
                .retryWhen(
                        Retry.backoff(
                                3,
                                Duration.ofMillis(500))
                )
                .onErrorResume(error -> {
                    log.error("CotizarConRetry error", error);
                    return Mono.empty();
                });
    }
}
