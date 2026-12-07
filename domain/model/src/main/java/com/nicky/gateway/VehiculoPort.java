package com.nicky.gateway;

import com.nicky.model.vehiculo.Vehiculo;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface VehiculoPort {
    Mono<Vehiculo> buscarPorPlaca(String placa);
}
