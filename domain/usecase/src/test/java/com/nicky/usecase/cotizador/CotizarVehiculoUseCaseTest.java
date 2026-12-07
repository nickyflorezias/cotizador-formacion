package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;
import com.nicky.usecase.Ejemplos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CotizarVehiculoUseCaseTest {

    @Mock
    private CotizacionPort cotizacionPort;

    @Mock
    private Function<Cotizacion, Cotizacion> motorRecargos;

    private CotizarVehiculoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CotizarVehiculoUseCase(
                motorRecargos,
                cotizacionPort,
                new BigDecimal("0.03")
        );
    }

    @Test
    void debeCrearCotizacionCuandoLosDatosSonValidos() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Mono.empty());

        when(motorRecargos.apply(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(cotizacionPort.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(
                        useCase.ejecutar(cliente, vehiculo, LocalDate.now()))
                .assertNext(resultado -> {
                    assertInstanceOf(Resultado.Ok.class, resultado);

                    Cotizacion cotizacion = ((Resultado.Ok<Cotizacion>) resultado).valor();

                    assertEquals(cliente, cotizacion.cliente());
                    assertEquals(vehiculo, cotizacion.vehiculo());
                })
                .verifyComplete();
    }

    @Test
    void debeDevolverErrorCuandoYaExisteCotizacionParaLaPlaca() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        Cotizacion existente = mock(Cotizacion.class);

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Mono.just(existente));

        StepVerifier.create(useCase.ejecutar(cliente, vehiculo, LocalDate.now()))
                .assertNext(resultado -> {
                    assertInstanceOf(Resultado.Error.class, resultado);
                    assertEquals(List.of("Ya existe una cotización para la placa ABC123"), ((Resultado.Error<Cotizacion>) resultado).motivos());
                })
                .verifyComplete();
    }

    @Test
    void debeRetornarErrorCuandoLaCotizacionNoEsValida() {
        Cliente cliente = Ejemplos.clienteDeEdad(17);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar(cliente, vehiculo, LocalDate.now()))
                .assertNext(resultado -> {
                    assertInstanceOf(Resultado.Error.class, resultado);
                })
                .verifyComplete();
    }

    @Test
    void debeAplicarMotorRecargosAntesDeGuardar() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Mono.empty());

        Cotizacion cotizacionConRecargos = mock(Cotizacion.class);

        when(motorRecargos.apply(any(Cotizacion.class)))
                .thenReturn(cotizacionConRecargos);

        when(cotizacionPort.guardar(cotizacionConRecargos))
                .thenReturn(Mono.just(cotizacionConRecargos));

        StepVerifier.create(useCase.ejecutar(cliente, vehiculo, LocalDate.now()))
                .assertNext(resultado -> {
                    assertInstanceOf(Resultado.Ok.class, resultado);
                })
                .verifyComplete();
    }
}
