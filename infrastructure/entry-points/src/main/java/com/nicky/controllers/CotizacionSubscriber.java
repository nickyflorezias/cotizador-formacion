package com.nicky.controllers;

import com.nicky.model.cotizacion.Cotizacion;
import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;

public class CotizacionSubscriber extends BaseSubscriber<Cotizacion> {
    @Override
    protected void hookOnSubscribe(Subscription subscription) {
        System.out.println("Suscrito");
        request(5);
    }

    @Override
    protected void hookOnNext(Cotizacion value) {
        System.out.println("Recibido: " + value);
    }

    @Override
    protected void hookOnComplete() {
        System.out.println("Completado");
    }

    @Override
    protected void hookOnError(Throwable throwable) {
        System.out.println("Error: " + throwable.getMessage());
    }
}
