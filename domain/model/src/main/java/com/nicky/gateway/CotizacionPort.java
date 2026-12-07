package com.nicky.gateway;

import com.nicky.model.cotizacion.Cotizacion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

public interface CotizacionPort {
    Mono<Cotizacion> guardar(Cotizacion cotizacion);
    Flux<Cotizacion> obtenerTodos();
    Mono<Cotizacion> buscarPorPlacaVehiculo(String placa);
}
