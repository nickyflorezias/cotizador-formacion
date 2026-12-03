package com.nicky.model.cotizacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteRangoPrimaTest {

    @Test
    public void debeCrearReporteExitosamenteConDataValida() {
        ReporteRangoPrima reporteRangoPrima = new ReporteRangoPrima(
                "ALTA", 2
        );
        assertEquals("ALTA", reporteRangoPrima.rango());
    }

    @Test
    public void debeLanzarExceptionCuandoPropiedadObligatoriaNoEsta() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ReporteRangoPrima(null, 2)
        );
    }
}