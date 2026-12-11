package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.usecase.Ejemplos;
import com.nicky.usecase.ReactorTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtenerCotizacionesUseCaseTest extends ReactorTest {

    @Mock
    private CotizacionPort cotizacionPort;

    private ObtenerCotizacionesUseCase useCase;

    @BeforeEach
    void setUp() {
        this.useCase = new ObtenerCotizacionesUseCase(
                cotizacionPort
        );
    }

    @Test
    void debeDevolverFluxDeCotizaciones() {
        when(cotizacionPort.obtenerTodos())
                .thenReturn(Flux.just(Ejemplos.cotizacion(22, 2016, "60000000", "1800000")));

        StepVerifier.create(useCase.ejecutar())
                .expectNextCount(1)
                .verifyComplete();
    }

}