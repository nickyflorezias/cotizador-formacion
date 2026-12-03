package com.nicky.model.cotizacion;

import static com.nicky.model.shared.Precondiciones.obligatorio;

public record ReporteRangoPrima(
        String rango,
        Integer cantidadCotizaciones
) {
    public ReporteRangoPrima {
        rango = obligatorio(rango, "rango");
    }
}
