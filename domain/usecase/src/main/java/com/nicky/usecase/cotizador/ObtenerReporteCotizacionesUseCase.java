package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.cotizacion.ReporteRamoCotizacion;
import com.nicky.model.cotizacion.ReporteRangoPrima;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class ObtenerReporteCotizacionesUseCase {

    private final CotizacionPort cotizacionPort;

    public ObtenerReporteCotizacionesUseCase(CotizacionPort cotizacionPort) {
        this.cotizacionPort = cotizacionPort;
    }

    public Flux<ReporteRamoCotizacion> ejecutar() {
        return cotizacionPort.obtenerTodos()
                .groupBy(Cotizacion::ramo)
                .flatMap(grupoRamo ->
                        generarReporteRangos(grupoRamo)
                                .map(reportes ->
                                        new ReporteRamoCotizacion(
                                                grupoRamo.key(),
                                                reportes
                                        ))
                );
    }

    private Mono<List<ReporteRangoPrima>> generarReporteRangos(
            Flux<Cotizacion> cotizaciones) {

        return cotizaciones
                .groupBy(Cotizacion::obtenerRangoPrima)
                .flatMap(grupo ->
                        grupo.count()
                                .map(cantidad ->
                                        new ReporteRangoPrima(
                                                grupo.key().name(),
                                                cantidad.intValue())))
                .collectList();
    }

}
