package com.nicky.model.cotizacion;

import com.nicky.model.enums.Ramo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReporteRamoCotizacionTest {

    @Test
    public void debeCrearReporteExitosamenteConDataValida() {
        ReporteRamoCotizacion reporteRamoCotizacion = new ReporteRamoCotizacion(
                Ramo.VEHICULOS,
                List.of(
                        new ReporteRangoPrima("ALTA", 2),
                        new ReporteRangoPrima("MEDIA", 5)
                )
        );
        assertEquals(Ramo.VEHICULOS, reporteRamoCotizacion.ramo());
    }

    @Test
    public void debeLanzarExceptionCuandoPropiedaRamodObligatoriaNoEsta() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ReporteRamoCotizacion(
                        null,
                        List.of(
                                new ReporteRangoPrima("ALTA", 2),
                                new ReporteRangoPrima("MEDIA", 5)
                        )
                )
        );
    }

    @Test
    public void debeLanzarExceptionCuandoPropiedaRangoPrimaObligatoriaNoEsta() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ReporteRamoCotizacion(
                        null,
                        List.of(
                                new ReporteRangoPrima(null, 2),
                                new ReporteRangoPrima("MEDIA", 5)
                        )
                )
        );
    }
}