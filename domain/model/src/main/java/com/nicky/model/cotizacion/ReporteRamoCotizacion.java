package com.nicky.model.cotizacion;

import com.nicky.model.enums.Ramo;

import java.util.List;

import static com.nicky.model.shared.Precondiciones.obligatorio;

public record ReporteRamoCotizacion(
        Ramo ramo,
        List<ReporteRangoPrima> rangosPrima
) {
    public ReporteRamoCotizacion {
        ramo = obligatorio(ramo, "ramo");

        rangosPrima = List.copyOf(obligatorio(rangosPrima, "rangosPrima"));
    }
}
