package com.nicky.usecase.service;

import com.nicky.gateway.ClientePort;
import com.nicky.gateway.CotizacionPort;
import com.nicky.gateway.VehiculoPort;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CotizarVehiculoServiceTest {

    @Mock
    private ClientePort clientePort;

    @Mock
    private VehiculoPort vehiculoPort;

    @Mock
    private CotizacionPort cotizacionPort;

    @InjectMocks
    private CotizarVehiculoService service;

    @Test
    void debeRetornarErrorCuandoDocumentoEsNull() {
        Resultado<Cotizacion> resultado =
                service.ejecutar(null, "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoDocumentoEsVacio() {
        Resultado<Cotizacion> resultado =
                service.ejecutar("", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoPlacaEsNull() {
        Resultado<Cotizacion> resultado =
                service.ejecutar("12345678", null);

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoPlacaEsVacia() {
        Resultado<Cotizacion> resultado =
                service.ejecutar("12345678", "");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoClienteNoExiste() {

        when(clientePort.buscarPorDocumentoImperativo("123456"))
                .thenReturn(null);

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoVehiculoNoExiste() {

        Cliente cliente = Ejemplos.clienteDeEdad(30);

        when(clientePort.buscarPorDocumentoImperativo("123456"))
                .thenReturn(cliente);

        when(vehiculoPort.buscarPorPlacaImperativo("ABC123"))
                .thenReturn(null);

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoYaExisteCotizacion() {

        Cliente cliente = Ejemplos.clienteDeEdad(30);
        Vehiculo vehiculo =
                Ejemplos.vehiculoNoBlindado(2022, "6000000");

        Cotizacion existente =
                Cotizacion.inicial(
                        cliente,
                        vehiculo,
                        LocalDate.now(),
                        new BigDecimal("100000")
                );

        when(clientePort.buscarPorDocumentoImperativo("123456"))
                .thenReturn(cliente);

        when(vehiculoPort.buscarPorPlacaImperativo("ABC123"))
                .thenReturn(vehiculo);

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.of(existente));

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeRetornarErrorCuandoClienteEsMenorDeEdad() {

        Cliente cliente = Ejemplos.clienteDeEdad(17);
        Vehiculo vehiculo =
                Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(clientePort.buscarPorDocumentoImperativo("123456"))
                .thenReturn(cliente);

        when(vehiculoPort.buscarPorPlacaImperativo("ABC123"))
                .thenReturn(vehiculo);

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.empty());

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);
    }

    @Test
    void debeCrearCotizacionCuandoLosDatosSonValidos() {

        Cliente cliente = Ejemplos.clienteDeEdad(30);

        Vehiculo vehiculo =
                Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(clientePort.buscarPorDocumentoImperativo("123456"))
                .thenReturn(cliente);

        when(vehiculoPort.buscarPorPlacaImperativo("ABC123"))
                .thenReturn(vehiculo);

        when(cotizacionPort.buscarPorPlacaVehiculo("ABC123"))
                .thenReturn(Optional.empty());

        when(cotizacionPort.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Ok.class, resultado);

        verify(cotizacionPort)
                .guardar(any(Cotizacion.class));
    }
}