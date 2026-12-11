package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.cotizacion.ReporteRamoCotizacion;
import com.nicky.model.enums.Ramo;
import com.nicky.model.validacion.Resultado;
import com.nicky.usecase.Ejemplos;
import com.nicky.usecase.ReactorTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class ObtenerReporteCotizacionesUseCaseTest extends ReactorTest {

    @Mock
    private CotizacionPort cotizacionPort;

    @InjectMocks
    private ObtenerReporteCotizacionesUseCase useCase;

    @Test
    void debeRetornarListaVaciaCuandoNoHayCotizaciones() {
        when(cotizacionPort.obtenerTodos())
                .thenReturn(Flux.empty());

        StepVerifier.create(useCase.ejecutar())
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    void debeAgruparPorRamo() {
        Cotizacion vehiculo1 = Ejemplos.cotizacion(60, 2026, "60000000", "61800000");
        Cotizacion vehiculo2 = Ejemplos.cotizacionNoBlindado(60, 2026, "60000000", "61800000");

        when(cotizacionPort.obtenerTodos())
                .thenReturn(Flux.just(
                        vehiculo1,
                        vehiculo2
                ));

        StepVerifier.create(useCase.ejecutar())
                .assertNext(reporteRamoCotizacion -> {
                    assertEquals(Ramo.VEHICULOS, reporteRamoCotizacion.ramo());
                })
                .verifyComplete();
    }
}