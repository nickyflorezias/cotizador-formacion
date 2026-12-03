package com.nicky.usecase.cotizador;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipoReporteTest {

    @Test
    void debeContenerValoresEsperados() {
        assertEquals(2, TipoReporte.values().length);

        assertEquals(
                TipoReporte.SECUENCIAL,
                TipoReporte.valueOf("SECUENCIAL")
        );

        assertEquals(
                TipoReporte.PARALELO,
                TipoReporte.valueOf("PARALELO")
        );
    }
}