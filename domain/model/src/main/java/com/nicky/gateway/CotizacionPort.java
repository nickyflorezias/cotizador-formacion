package com.nicky.gateway;

import com.nicky.model.cotizacion.Cotizacion;

import java.util.List;
import java.util.Optional;

public interface CotizacionPort {
    Cotizacion guardar(Cotizacion cotizacion);
    List<Cotizacion> obtenerTodos();
    Optional<Cotizacion> buscarPorPlacaVehiculo(String placa);
}
