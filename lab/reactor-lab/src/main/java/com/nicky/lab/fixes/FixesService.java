package com.nicky.lab.fixes;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FixesService {
    public Mono<String> obtenerTarifa() {
        return Mono.fromSupplier(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return "OK";
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
