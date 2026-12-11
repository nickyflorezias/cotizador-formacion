package com.nicky.usecase.cotizador;

import com.nicky.usecase.ReactorTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipoReporteTest extends ReactorTest {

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