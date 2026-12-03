package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;
import com.nicky.usecase.Ejemplos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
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

    @InjectMocks
    private CotizarVehiculoUseCase useCase;

    @Test
    void debeCrearCotizacionCuandoLosDatosSonValidos() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.empty());

        when(motorRecargos.apply(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(cotizacionPort.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Resultado<Cotizacion> resultado =
                useCase.ejecutar(cliente, vehiculo, LocalDate.now());

        assertInstanceOf(Resultado.Ok.class, resultado);

        verify(cotizacionPort).guardar(any(Cotizacion.class));
        verify(motorRecargos).apply(any(Cotizacion.class));
    }

    @Test
    void debeLanzarExceptionCuandoYaExisteCotizacionParaLaPlaca() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        Cotizacion existente = mock(Cotizacion.class);

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.of(existente));

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.ejecutar(cliente, vehiculo, LocalDate.now())
                );

        assertEquals(
                "Ya existe una cotización para el vehículo con placa: ABC123",
                exception.getMessage()
        );

        verify(cotizacionPort, never()).guardar(any());
    }

    @Test
    void debeRetornarErrorCuandoLaCotizacionNoEsValida() {
        Cliente cliente = Ejemplos.clienteDeEdad(17);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.empty());

        Resultado<Cotizacion> resultado =
                useCase.ejecutar(cliente, vehiculo, LocalDate.now());

        assertInstanceOf(Resultado.Error.class, resultado);

        verify(cotizacionPort, never()).guardar(any());
        verifyNoInteractions(motorRecargos);
    }

    @Test
    void debeAplicarMotorRecargosAntesDeGuardar() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo = Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.empty());

        Cotizacion cotizacionConRecargos = mock(Cotizacion.class);

        when(motorRecargos.apply(any(Cotizacion.class)))
                .thenReturn(cotizacionConRecargos);

        when(cotizacionPort.guardar(cotizacionConRecargos))
                .thenReturn(cotizacionConRecargos);

        Resultado<Cotizacion> resultado =
                useCase.ejecutar(cliente, vehiculo, LocalDate.now());

        assertInstanceOf(Resultado.Ok.class, resultado);

        verify(motorRecargos).apply(any(Cotizacion.class));
        verify(cotizacionPort).guardar(cotizacionConRecargos);
    }
}