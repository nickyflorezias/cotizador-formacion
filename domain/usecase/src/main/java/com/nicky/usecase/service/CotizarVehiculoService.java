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
import java.util.Optional;

public class CotizarVehiculoService {

    private final ClientePort clientePort;
    private final VehiculoPort vehiculoPort;
    private final CotizacionPort cotizacionPort;

    public CotizarVehiculoService(
            ClientePort clientePort,
            VehiculoPort vehiculoPort,
            CotizacionPort cotizacionPort) {
        this.clientePort = clientePort;
        this.vehiculoPort = vehiculoPort;
        this.cotizacionPort = cotizacionPort;
    }

    public Resultado<Cotizacion> ejecutar(String documento, String placa) {

        if (documento == null || documento.isBlank()) {
            return Resultado.error(List.of("Documento obligatorio"));
        }

        if (placa == null || placa.isBlank()) {
            return Resultado.error(List.of("Placa obligatoria"));
        }

        Cliente cliente = clientePort.buscarPorDocumentoImperativo(documento);

        if (cliente == null) {
            return Resultado.error(List.of("Cliente no encontrado"));
        }

        Vehiculo vehiculo = vehiculoPort.buscarPorPlacaImperativo(placa);

        if (vehiculo == null) {
            return Resultado.error(List.of("Vehiculo no encontrado"));
        }

        Optional<Cotizacion> existente =
                cotizacionPort.buscarPorPlacaVehiculo(placa);

        if (existente.isPresent()) {
            return Resultado.error(List.of("Ya existe una cotizacion para la placa"));
        }

        BigDecimal primaBase =
                vehiculo.valorComercial()
                        .multiply(new BigDecimal("0.02"));

        Cotizacion cotizacion =
                Cotizacion.inicial(
                        cliente,
                        vehiculo,
                        LocalDate.now(),
                        primaBase
                );

        if (cliente.edadEn(LocalDate.now()) < 18) {
            return Resultado.error(List.of("Cliente menor de edad"));
        }

        Cotizacion guardada =
                cotizacionPort.guardar(cotizacion);

        return Resultado.ok(guardada);
    }
}