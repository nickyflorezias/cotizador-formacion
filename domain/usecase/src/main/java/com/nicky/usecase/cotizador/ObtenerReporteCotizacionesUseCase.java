package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.cotizacion.ReporteRamoCotizacion;
import com.nicky.model.cotizacion.ReporteRangoPrima;
import com.nicky.model.enums.Ramo;
import com.nicky.model.validacion.Resultado;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ObtenerReporteCotizacionesUseCase {

    private final CotizacionPort cotizacionPort;

    public ObtenerReporteCotizacionesUseCase(CotizacionPort cotizacionPort) {
        this.cotizacionPort = cotizacionPort;
    }

    public Resultado<List<ReporteRamoCotizacion>> ejecutarSecuencial() {
        return ejecutar(false);
    }

    public Resultado<List<ReporteRamoCotizacion>> ejecutarParalelo() {
        return ejecutar(true);
    }

    private Resultado<List<ReporteRamoCotizacion>> ejecutar(boolean paralelo) {
        List<Cotizacion> cotizaciones = cotizacionPort.obtenerTodos();

        Stream<Cotizacion> stream = paralelo
                ? cotizaciones.parallelStream()
                : cotizaciones.stream();

        return Resultado.ok(
                stream.collect(Collectors.groupingBy(Cotizacion::ramo))
                        .entrySet()
                        .stream()
                        .map(this::crearReporteRamo)
                        .toList()
        );
    }

    private ReporteRamoCotizacion crearReporteRamo(
            Map.Entry<Ramo, List<Cotizacion>> entry) {

        return new ReporteRamoCotizacion(
                entry.getKey(),
                generarReporteRangos(entry.getValue().stream())
        );
    }

    private List<ReporteRangoPrima> generarReporteRangos(
            Stream<Cotizacion> stream) {

        return stream
                .collect(
                        Collectors.groupingBy(
                                Cotizacion::obtenerRangoPrima,
                                Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry ->
                        new ReporteRangoPrima(
                                entry.getKey().name(),
                                entry.getValue().intValue()))
                .toList();
    }
}
