package com.nicky.controllers;

import com.nicky.model.cotizacion.Cotizacion;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;

@Slf4j
public class CotizacionSubscriber extends BaseSubscriber<Cotizacion> {

    @Override
    protected void hookOnSubscribe(@NonNull Subscription subscription) {
        log.info("Suscrito");
        request(5);
    }

    @Override
    protected void hookOnNext(@NonNull Cotizacion value) {
        log.info("Recibido: {}", value);
    }

    @Override
    protected void hookOnComplete() {
        log.info("completado");
    }

    @Override
    protected void hookOnError(Throwable throwable) {
        log.error("Error {}", throwable.getMessage());
    }
}
