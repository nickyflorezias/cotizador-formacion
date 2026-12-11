package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.gateway.TarifadorPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.enums.Ramo;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;
import com.nicky.usecase.Ejemplos;
import com.nicky.usecase.ReactorTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CotizarVehiculoUseCaseTest extends ReactorTest {

    @Mock
    private CotizacionPort cotizacionPort;

    @Mock
    private TarifadorPort tarifadorPort;

    private CotizarVehiculoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CotizarVehiculoUseCase(cotizacionPort, tarifadorPort);
    }

    @Test
    void debeGuardarCotizacionConDatosValidos() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");
        when(cotizacionPort.buscarPorPlacaVehiculo(anyString())).thenReturn(Mono.empty());

        when(tarifadorPort.cotizarTodas(cliente, vehiculo, LocalDate.now())).thenReturn(Flux.just(new Cotizacion(cliente, vehiculo, LocalDate.now(), new BigDecimal("1000000"), List.of(), Ramo.VEHICULOS, 1L)));

        when(cotizacionPort.guardar(any(Cotizacion.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.ejecutar(cliente, vehiculo, LocalDate.now())).assertNext(cotizacion -> {
            assertInstanceOf(Resultado.Ok.class, cotizacion);
        }).verifyComplete();
    }

    @Test
    void debeDevolverErrorCuandoYaExisteCotizacionParaLaPlaca() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        Cotizacion existente = mock(Cotizacion.class);

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123")).thenReturn(Mono.just(existente));

        StepVerifier.create(useCase.ejecutar(cliente, vehiculo, LocalDate.now())).assertNext(resultado -> {
            assertInstanceOf(Resultado.Error.class, resultado);
            assertEquals(List.of("Ya existe una cotización para la placa ABC123"), ((Resultado.Error<Cotizacion>) resultado).motivos());
        }).verifyComplete();
    }

    @Test
    void debeRetornarErrorCuandoClienteEsMenorDeEdad() {

        Cliente cliente = Ejemplos.clienteDeEdad(17);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo(anyString())).thenReturn(Mono.empty());

        when(tarifadorPort.cotizarTodas(any(), any(), any())).thenReturn(Flux.just(new Cotizacion(cliente, vehiculo, LocalDate.now(), new BigDecimal("1000000"), List.of(), Ramo.VEHICULOS, 1L)));

        StepVerifier.create(useCase.ejecutar(cliente, vehiculo, LocalDate.now())).assertNext(resultado -> {

            assertInstanceOf(Resultado.Error.class, resultado);

            Resultado.Error<Cotizacion> error = (Resultado.Error<Cotizacion>) resultado;

            assertEquals(List.of("El cliente debe ser mayor de edad"), error.motivos());
        }).verifyComplete();

        verify(cotizacionPort, never()).guardar(any());
    }

    @Test
    void debeSeleccionarLaCotizacionMasEconomica() {

        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        Cotizacion costosa =
                new Cotizacion(
                        cliente,
                        vehiculo,
                        LocalDate.now(),
                        new BigDecimal("2000000"),
                        List.of(),
                        Ramo.VEHICULOS,
                        1L);

        Cotizacion barata =
                new Cotizacion(
                        cliente,
                        vehiculo,
                        LocalDate.now(),
                        new BigDecimal("1000000"),
                        List.of(),
                        Ramo.VEHICULOS,
                        2L);

        when(cotizacionPort.buscarPorPlacaVehiculo(anyString()))
                .thenReturn(Mono.empty());

        when(tarifadorPort.cotizarTodas(any(), any(), any()))
                .thenReturn(Flux.just(costosa, barata));

        when(cotizacionPort.guardar(any(Cotizacion.class)))
                .thenAnswer(i -> Mono.just(i.getArgument(0)));

        StepVerifier.create(
                        useCase.ejecutar(
                                cliente,
                                vehiculo,
                                LocalDate.now()))
                .assertNext(resultado -> {

                    Resultado.Ok<Cotizacion> ok =
                            (Resultado.Ok<Cotizacion>) resultado;

                    assertEquals(
                            0,
                            new BigDecimal("1000000")
                                    .compareTo(ok.valor().primaBase())
                    );

                    assertEquals(
                            2L,
                            ok.valor().aseguradoraId());
                })
                .verifyComplete();
    }

    @Test
    void debeMantenerLaCotizacionActualCuandoEsMasEconomica() {

        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        Cotizacion costosa =
                new Cotizacion(
                        cliente,
                        vehiculo,
                        LocalDate.now(),
                        new BigDecimal("2000000"),
                        List.of(),
                        Ramo.VEHICULOS,
                        1L);

        Cotizacion barata =
                new Cotizacion(
                        cliente,
                        vehiculo,
                        LocalDate.now(),
                        new BigDecimal("1000000"),
                        List.of(),
                        Ramo.VEHICULOS,
                        2L);

        when(cotizacionPort.buscarPorPlacaVehiculo(anyString()))
                .thenReturn(Mono.empty());

        when(tarifadorPort.cotizarTodas(any(), any(), any()))
                .thenReturn(Flux.just(barata, costosa));

        when(cotizacionPort.guardar(any()))
                .thenAnswer(i -> Mono.just(i.getArgument(0)));

        StepVerifier.create(
                        useCase.ejecutar(cliente, vehiculo, LocalDate.now()))
                .assertNext(resultado -> {

                    Resultado.Ok<Cotizacion> ok =
                            (Resultado.Ok<Cotizacion>) resultado;

                    assertEquals(
                            0,
                            barata.obtenerPrimaTotal()
                                    .compareTo(ok.valor().obtenerPrimaTotal()));
                })
                .verifyComplete();
    }

}
