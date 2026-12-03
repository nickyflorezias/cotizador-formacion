package com.nicky.model.validacion;

import com.nicky.model.cotizacion.Cotizacion;

import java.util.List;
import java.util.Optional;

public final class ValidadorCotizacion {
    private static final ReglaValidacion CLIENTE_MAYOR_DE_EDAD = ReglaValidacion.rechazarSi(
            cotizacion -> cotizacion.edadCliente() < 18,
            "El cliente debe ser mayor de edad"
    );

    private static final ReglaValidacion VEHICULO_NO_MUY_ANTIGUO = ReglaValidacion.rechazarSi(
            cotizacion -> cotizacion.antiguedadVehiculo() > 20,
            "El vehiculo supera los años de antiguedad"
    );

    public static final List<ReglaValidacion> ESTANDAR = List.of(CLIENTE_MAYOR_DE_EDAD, VEHICULO_NO_MUY_ANTIGUO);

    private ValidadorCotizacion() {
    }

    public static Resultado<Cotizacion> validar(Cotizacion cotizacion) {
        return validar(cotizacion, ESTANDAR);
    }

    public static Resultado<Cotizacion> validar(Cotizacion cotizacion, List<ReglaValidacion> reglas) {
        List<String> motivos = reglas.stream()
                .map(reglaValidacion -> reglaValidacion.validar(cotizacion))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        return motivos.isEmpty() ? Resultado.ok(cotizacion) : Resultado.error(motivos);
    }
}
