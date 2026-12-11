package com.nicky.lab.issues;

import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class IssuesService {
    public Mono<String> obtenerTarifa() {
        return Mono.fromSupplier(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return "Ok";
        });
    }

    public Mono<String> leerArchivo() {
        return Mono.fromSupplier(() ->
        {
            try {
                return Files.readString(
                        Path.of("../cotizacion.txt"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
