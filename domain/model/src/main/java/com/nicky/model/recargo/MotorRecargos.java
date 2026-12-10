package com.nicky.model.recargo;

import com.nicky.model.cotizacion.Cotizacion;

import java.util.List;
import java.util.function.Function;

public class MotorRecargos {
    private MotorRecargos() {
    }

    public static Function<Cotizacion, Cotizacion> componer(List<Function<Cotizacion, Cotizacion>> reglas) {
        return reglas.stream().reduce(Function.identity(), Function::andThen);
    }
}
