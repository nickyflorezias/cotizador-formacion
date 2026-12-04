package com.nicky.usecase.service;

import com.nicky.gateway.ClientePort;
import com.nicky.gateway.CotizacionPort;
import com.nicky.gateway.VehiculoPort;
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

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CotizarVehiculoFuncionalTest {

    @Mock
    private ClientePort clientePort;

    @Mock
    private VehiculoPort vehiculoPort;

    @Mock
    private CotizacionPort cotizacionPort;

    private CotizarVehiculoFuncional service;

    @BeforeEach
    void setUp() {
        this.service = new CotizarVehiculoFuncional(
                clientePort,
                vehiculoPort,
                cotizacionPort,
                new BigDecimal("0.03")
        );
    }

    @Test
    void debeRetornarErrorCuandoClienteNoExiste() {

        when(clientePort.buscarPorDocumentoFuncional("123456"))
                .thenReturn(Optional.empty());

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);

        verifyNoInteractions(vehiculoPort);
        verify(cotizacionPort, never()).guardar(any());
    }

    @Test
    void debeRetornarErrorCuandoClienteEsMenorDeEdad() {

        Cliente cliente = Ejemplos.clienteDeEdad(17);

        when(clientePort.buscarPorDocumentoFuncional("123456"))
                .thenReturn(Optional.of(cliente));

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);

        verifyNoInteractions(vehiculoPort);
        verify(cotizacionPort, never()).guardar(any());
    }

    @Test
    void debeRetornarErrorCuandoElVehiculoNoFueEncontrado() {
        Cliente cliente = Ejemplos.clienteDeEdad(30);

        when(clientePort.buscarPorDocumentoFuncional("123456"))
                .thenReturn(Optional.of(cliente));

        when(vehiculoPort.buscarPorPlacaFuncional("ABC123"))
                .thenReturn(Optional.empty());

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Error.class, resultado);

        verifyNoInteractions(cotizacionPort);
        verify(cotizacionPort, never()).guardar(any());
    }


    @Test
    void debeCrearCotizacionCuandoDatosSonValidos() {

        Cliente cliente = Ejemplos.clienteDeEdad(30);

        Vehiculo vehiculo =
                Ejemplos.vehiculoNoBlindado(2022, "6000000");

        when(clientePort.buscarPorDocumentoFuncional("123456"))
                .thenReturn(Optional.of(cliente));

        when(vehiculoPort.buscarPorPlacaFuncional("ABC123"))
                .thenReturn(Optional.of(vehiculo));

        when(cotizacionPort.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Resultado<Cotizacion> resultado =
                service.ejecutar("123456", "ABC123");

        assertInstanceOf(Resultado.Ok.class, resultado);

        verify(cotizacionPort).guardar(any(Cotizacion.class));
    }
}