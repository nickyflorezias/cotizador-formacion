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

    public static Function<Cotizacion, Cotizacion> estandar() {
        return componer(List.of(Recargos.CONDUCTOR_JOVEN, Recargos.VALOR_ALTO, Recargos.VEHICULO_ANTIGUO, Recargos.VEHICULO_BLINDADO));
    }
}
