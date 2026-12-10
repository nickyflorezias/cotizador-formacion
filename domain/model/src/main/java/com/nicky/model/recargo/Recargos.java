package com.nicky.model.recargo;

import com.nicky.model.cotizacion.AjustePrima;
import com.nicky.model.cotizacion.Cotizacion;

import java.math.BigDecimal;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Recargos {
    private static final Function<BigDecimal, Function<Cotizacion, BigDecimal>> PORCENTAJE_DE_LA_BASE =
            porcentaje -> cotizacion -> cotizacion.primaBase().multiply(porcentaje);

    private Recargos() {
    }

    public static Function<Cotizacion, Cotizacion> recargoSi(
            Predicate<Cotizacion> condicion, String concepto, BigDecimal porcentaje
    ) {
        Function<Cotizacion, BigDecimal> calcularMonto = PORCENTAJE_DE_LA_BASE.apply(porcentaje);

        return cotizacion -> condicion.test(cotizacion)
                ? cotizacion.conAjuste(new AjustePrima(concepto, calcularMonto.apply(cotizacion)))
                : cotizacion;
    }
}
