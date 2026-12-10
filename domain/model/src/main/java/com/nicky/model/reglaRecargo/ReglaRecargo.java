package com.nicky.model.reglaRecargo;

import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.enums.Criterio;
import com.nicky.model.recargo.Recargos;

import java.math.BigDecimal;
import java.util.function.Function;

public record ReglaRecargo(
        Criterio criterio,
        BigDecimal umbral,
        BigDecimal porcentaje
) {
    public Function<Cotizacion, Cotizacion> aFunction() {
        return Recargos.recargoSi(criterio.condicion(umbral), criterio.concepto(umbral), porcentaje);
    }
}
