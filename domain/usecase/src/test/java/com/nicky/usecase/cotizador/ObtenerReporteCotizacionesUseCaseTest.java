package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.cotizacion.ReporteRamoCotizacion;
import com.nicky.model.enums.Ramo;
import com.nicky.model.validacion.Resultado;
import com.nicky.usecase.Ejemplos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class ObtenerReporteCotizacionesUseCaseTest {

    @Mock
    private CotizacionPort cotizacionPort;

    @InjectMocks
    private ObtenerReporteCotizacionesUseCase useCase;

    @Test
    void debeGenerarReporteSecuencial() {
        List<Cotizacion> cotizaciones = List.of(
                Ejemplos.cotizacion(22, 2022, "60000000", "61800000"),
                Ejemplos.cotizacion(50, 2026, "60000000", "61800000"),
                Ejemplos.cotizacion(40, 2016, "60000000", "61800000")
        );

        when(cotizacionPort.obtenerTodos())
                .thenReturn(cotizaciones);

        Resultado<List<ReporteRamoCotizacion>> resultado =
                useCase.ejecutarSecuencial();

        assertInstanceOf(Resultado.Ok.class, resultado);

        Resultado.Ok<List<ReporteRamoCotizacion>> ok =
                (Resultado.Ok<List<ReporteRamoCotizacion>>) resultado;

        assertEquals(1, ok.valor().size());

        verify(cotizacionPort).obtenerTodos();
    }

    @Test
    void debeGenerarReporteParalelo() {
        List<Cotizacion> cotizaciones = List.of(
                Ejemplos.cotizacion(22, 2022, "60000000", "61800000"),
                Ejemplos.cotizacion(50, 2026, "60000000", "61800000"),
                Ejemplos.cotizacion(40, 2016, "60000000", "61800000")
        );

        when(cotizacionPort.obtenerTodos())
                .thenReturn(cotizaciones);

        Resultado<List<ReporteRamoCotizacion>> resultado =
                useCase.ejecutarParalelo();

        assertInstanceOf(Resultado.Ok.class, resultado);

        Resultado.Ok<List<ReporteRamoCotizacion>> ok =
                (Resultado.Ok<List<ReporteRamoCotizacion>>) resultado;

        assertEquals(1, ok.valor().size());

        verify(cotizacionPort).obtenerTodos();
    }

    @Test
    void debeRetornarListaVaciaCuandoNoHayCotizaciones() {
        when(cotizacionPort.obtenerTodos())
                .thenReturn(List.of());

        Resultado<List<ReporteRamoCotizacion>> resultado =
                useCase.ejecutarSecuencial();

        Resultado.Ok<List<ReporteRamoCotizacion>> ok =
                (Resultado.Ok<List<ReporteRamoCotizacion>>) resultado;

        assertTrue(ok.valor().isEmpty());
    }

    @Test
    void debeAgruparPorRamo() {
        Cotizacion vehiculo1 = Ejemplos.cotizacion(60, 2026, "60000000", "61800000");
        Cotizacion vehiculo2 = Ejemplos.cotizacionNoBlindado(60, 2026, "60000000", "61800000");

        when(cotizacionPort.obtenerTodos())
                .thenReturn(List.of(
                        vehiculo1,
                        vehiculo2
                ));

        Resultado<List<ReporteRamoCotizacion>> resultado =
                useCase.ejecutarSecuencial();

        Resultado.Ok<List<ReporteRamoCotizacion>> ok =
                (Resultado.Ok<List<ReporteRamoCotizacion>>) resultado;

        ReporteRamoCotizacion reporteVehiculos =
                ok.valor().stream()
                        .filter(r -> r.ramo() == Ramo.VEHICULOS)
                        .findFirst()
                        .orElseThrow();

        assertEquals(Ramo.VEHICULOS, reporteVehiculos.ramo());
    }
}