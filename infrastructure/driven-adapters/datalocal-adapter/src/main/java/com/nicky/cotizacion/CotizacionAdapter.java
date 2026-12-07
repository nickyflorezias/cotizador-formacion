package com.nicky.cotizacion;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public class CotizacionAdapter implements CotizacionPort {
    protected static Queue<Cotizacion> cotizaciones = new ConcurrentLinkedQueue<>();

    @Override
    public Mono<Cotizacion> guardar(Cotizacion cotizacion) {
        return Mono.fromSupplier(() -> {
            cotizaciones.add(cotizacion);
            return cotizacion;
        });
    }

    @Override
    public Flux<Cotizacion> obtenerTodos() {
        return Flux.defer(() -> Flux.fromIterable(cotizaciones));
    }

    @Override
    public Mono<Cotizacion> buscarPorPlacaVehiculo(String placa) {
        return Mono.justOrEmpty(
                cotizaciones.stream()
                        .filter(cotizacion -> cotizacion.vehiculo().placa().equals(placa))
                        .findFirst()
        );
    }
}
