package com.nicky.usecase.service;

import com.nicky.gateway.ClientePort;
import com.nicky.gateway.CotizacionPort;
import com.nicky.gateway.VehiculoPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CotizarVehiculoFuncional {
    private final ClientePort clientePort;
    private final VehiculoPort vehiculoPort;
    private final CotizacionPort cotizacionPort;
    private final BigDecimal tasaBase;

    public CotizarVehiculoFuncional(
            ClientePort clientePort,
            VehiculoPort vehiculoPort,
            CotizacionPort cotizacionPort,
            BigDecimal tasaBase) {
        this.clientePort = clientePort;
        this.vehiculoPort = vehiculoPort;
        this.cotizacionPort = cotizacionPort;
        this.tasaBase = tasaBase;
    }

    public Resultado<Cotizacion> ejecutar(String documento, String placa) {
        return buscarCliente(documento)
                .flatMap(this::validarEdad)
                .flatMap(cliente -> buscarVehiculo(placa)
                        .map(vehiculo -> Cotizacion.inicial(
                                cliente,
                                vehiculo,
                                LocalDate.now(),
                                vehiculo.valorComercial().multiply(new BigDecimal(this.tasaBase.toString())))
                        )
                )
                .map(cotizacionPort::guardar);
    }

    private Resultado<Cliente> buscarCliente(String documento) {
        return clientePort.buscarPorDocumentoFuncional(documento)
                .map(Resultado::ok)
                .orElseGet(() -> Resultado.error(List.of("Cliente no encontrado")));
    }

    private Resultado<Vehiculo> buscarVehiculo(String placa) {
        return vehiculoPort.buscarPorPlacaFuncional(placa)
                .map(Resultado::ok)
                .orElseGet(() -> Resultado.error(List.of("Vehiculo no encontrado")));
    }

    private Resultado<Cliente> validarEdad(Cliente cliente) {
        return cliente.edadEn(LocalDate.now()) < 18
                ? Resultado.error(List.of("Cliente menor de edad"))
                : Resultado.ok(cliente);
    }
}