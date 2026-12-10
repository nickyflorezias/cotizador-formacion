package com.nicky.model.cotizacion;

import com.nicky.model.Ejemplos;
import com.nicky.model.enums.Ramo;
import com.nicky.model.enums.RangoPrima;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CotizacionTest {

    private Cotizacion cotizacion;

    @BeforeEach
    void setUp() {
        cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(22), Ejemplos.vehiculoNoBlindado(2022, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );
    }

    @Test
    public void crearCotizacionExitosamenteConCamposNormalizados() {
        assertEquals("1020304050", cotizacion.cliente().cedula());
        assertEquals("ABC123", cotizacion.vehiculo().placa());
        assertEquals(22, cotizacion.edadCliente());
    }

    @Test
    public void obtenerTotalAjustesDevuelveLaSumaDeLosAjustes() {
        assertEquals(new BigDecimal("190000.00"), cotizacion.obtenerTotalAjustes());
    }

    @Test
    public void obtenerPrimaTotalDevuelveLaPrimaTotal() {
        assertEquals(new BigDecimal("61990000.00"), cotizacion.obtenerPrimaTotal());
    }

    @Test
    public void obtenerRangoPrimaDevuelveElRangoSegunLaPrimaAlta() {
        assertEquals(RangoPrima.ALTA, cotizacion.obtenerRangoPrima());
    }

    @Test
    public void obtenerRangoPrimaDevuelveElRangoSegunLaPrimaBaja() {
        Cotizacion cotizacionBaja = Cotizacion.inicial(Ejemplos.clienteDeEdad(22), Ejemplos.vehiculo(2022, "500000"), LocalDate.now(), new BigDecimal(515000), 1L);
        assertEquals(RangoPrima.BAJA, cotizacionBaja.obtenerRangoPrima());
    }

    @Test
    public void obtenerRangoPrimaDevuelveElRangoSegunLaPrimaMedia() {
        Cotizacion cotizacionMedia = Cotizacion.inicial(Ejemplos.clienteDeEdad(22), Ejemplos.vehiculo(2022, "2000000"), LocalDate.now(), new BigDecimal(2060000), 1L);
        assertEquals(RangoPrima.MEDIA, cotizacionMedia.obtenerRangoPrima());
    }
}
