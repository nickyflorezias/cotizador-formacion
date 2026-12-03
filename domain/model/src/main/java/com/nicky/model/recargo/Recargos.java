package com.nicky.model.recargo;

import com.nicky.model.cotizacion.AjustePrima;
import com.nicky.model.cotizacion.Cotizacion;

import java.math.BigDecimal;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Recargos {
    private static final BigDecimal UMBRAL_VALOR_ALTO = new BigDecimal("100000000");

    private static final Function<BigDecimal, Function<Cotizacion, BigDecimal>> PORCENTAJE_DE_LA_BASE =
            porcentaje -> cotizacion -> cotizacion.primaBase().multiply(porcentaje);

    public static final Function<Cotizacion, Cotizacion> VEHICULO_ANTIGUO = recargoSi(
            cotizacion -> cotizacion.antiguedadVehiculo() > 10,
            "Vehiculo con más de 10 años",
            new BigDecimal("0.10")
    );

    public static final Function<Cotizacion, Cotizacion> CONDUCTOR_JOVEN = recargoSi(
            cotizacion -> cotizacion.edadCliente() < 25,
            "Conductor menor de 25 años",
            new BigDecimal("0.15")
    );

    public static final Function<Cotizacion, Cotizacion> VALOR_ALTO = recargoSi(
            cotizacion -> cotizacion.vehiculo().valorComercial().compareTo(UMBRAL_VALOR_ALTO) > 0,
            "vehiculo de valor comercial alto",
            new BigDecimal("0.05")
    );

    public static final Function<Cotizacion, Cotizacion> VEHICULO_BLINDADO = recargoSi(
            cotizacion -> cotizacion.vehiculo().blindado(),
            "vehiculo blindado",
            new BigDecimal("0.20")
    );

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
