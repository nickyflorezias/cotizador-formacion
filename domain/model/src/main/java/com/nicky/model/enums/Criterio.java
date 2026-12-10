package com.nicky.model.enums;

import com.nicky.model.cotizacion.Cotizacion;

import java.math.BigDecimal;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public enum Criterio {
    VEHICULO_ANTIGUO("Vehiculo con %s años de antiguedad", (cotizacion, umbral) -> comparar(cotizacion.antiguedadVehiculo(), umbral) > 0),
    CONDUCTOR_JOVEN("Conductor menor de %s años", (cotizacion, umbral) -> comparar(cotizacion.edadCliente(), umbral) < 0),
    VALOR_ALTO("Vehiculo con valor comercial mayor a %s", (cotizacion, umbral) -> cotizacion.vehiculo().valorComercial().compareTo(umbral) > 0);

    private final String plantillaConcepto;
    private final BiPredicate<Cotizacion, BigDecimal> regla;

    Criterio(String plantillaConcepto, BiPredicate<Cotizacion, BigDecimal> regla) {
        this.plantillaConcepto = plantillaConcepto;
        this.regla = regla;
    }

    public Predicate<Cotizacion> condicion(BigDecimal umbral) {
        return cotizacion -> regla.test(cotizacion, umbral);
    }

    public String concepto(BigDecimal umbral) {
        return plantillaConcepto.formatted(umbral.stripTrailingZeros().toPlainString());
    }

    private static int comparar(int valor, BigDecimal umbral) {
        return BigDecimal.valueOf(valor).compareTo(umbral);
    }
}
