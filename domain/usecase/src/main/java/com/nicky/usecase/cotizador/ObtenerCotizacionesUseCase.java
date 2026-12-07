package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import reactor.core.publisher.Flux;

public class ObtenerCotizacionesUseCase {
    private final CotizacionPort cotizacionPort;

    public ObtenerCotizacionesUseCase(CotizacionPort cotizacionPort) {
        this.cotizacionPort = cotizacionPort;
    }

    public Flux<Cotizacion> ejecutar() {
        return this.cotizacionPort.obtenerTodos();
    }
}
