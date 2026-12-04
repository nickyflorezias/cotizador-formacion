package com.nicky.model.validacion;

import java.util.List;
import java.util.function.Function;

public sealed interface Resultado<T> permits Resultado.Ok, Resultado.Error {

    record Ok<T>(T valor) implements Resultado<T> {
    }

    record Error<T>(List<String> motivos) implements Resultado<T> {
        public Error {
            motivos = List.copyOf(motivos);
            if (motivos.isEmpty()) {
                throw new IllegalArgumentException("un Error debe tener al menos un motivo");
            }
        }
    }

    static <T> Resultado<T> ok(T valor) {
        return new Ok<>(valor);
    }

    static <T> Resultado<T> error(List<String> motivos) {
        return new Error<>(motivos);
    }

    default <R> Resultado<R> map(
            Function<? super T, ? extends R> transformacion) {

        return switch (this) {
            case Ok<T>(var valor) -> new Ok<>(transformacion.apply(valor));

            case Error<T>(var motivos) -> new Error<>(motivos);
        };
    }

    default <R> Resultado<R> flatMap(
            Function<? super T, Resultado<R>> transformacion) {

        return switch (this) {
            case Ok<T>(var valor) -> transformacion.apply(valor);

            case Error<T>(var motivos) -> new Error<>(motivos);
        };
    }
}
