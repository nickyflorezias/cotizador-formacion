package com.nicky.model.validacion;

import com.nicky.model.cotizacion.Cotizacion;

import java.util.Optional;
import java.util.function.Predicate;

@FunctionalInterface
public interface ReglaValidacion {
    Optional<String> validar(Cotizacion cotizacion);

    static ReglaValidacion rechazarSi(Predicate<Cotizacion> incumple, String motivo) {
        return cotizacion -> incumple.test(cotizacion) ? Optional.of(motivo) : Optional.empty();
    }
}
