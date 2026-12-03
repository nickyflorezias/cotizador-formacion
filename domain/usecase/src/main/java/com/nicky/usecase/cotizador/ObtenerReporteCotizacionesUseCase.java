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

public class ObtenerReporteCotizacionesUseCase {

    private final CotizacionPort cotizacionPort;

    public ObtenerReporteCotizacionesUseCase(CotizacionPort cotizacionPort) {
        this.cotizacionPort = cotizacionPort;
    }

    public Resultado<List<ReporteRamoCotizacion>> ejecutarSecuencial() {
        List<Cotizacion> cotizaciones = cotizacionPort.obtenerTodos();

        return Resultado.ok(
                cotizaciones.stream()
                        .collect(Collectors.groupingBy(Cotizacion::ramo))
                        .entrySet()
                        .stream()
                        .map(this::crearReporteRamoSecuencial)
                        .toList()
        );
    }

    public Resultado<List<ReporteRamoCotizacion>> ejecutarParalelo() {
        List<Cotizacion> cotizaciones = cotizacionPort.obtenerTodos();

        return Resultado.ok(
                cotizaciones.parallelStream()
                        .collect(Collectors.groupingBy(Cotizacion::ramo))
                        .entrySet()
                        .stream()
                        .map(this::crearReporteRamoParalelo)
                        .toList()
        );
    }

    private ReporteRamoCotizacion crearReporteRamoSecuencial(
            Map.Entry<Ramo, List<Cotizacion>> entry) {

        return new ReporteRamoCotizacion(
                entry.getKey(),
                generarReporteRangosSecuencial(entry.getValue())
        );
    }

    private ReporteRamoCotizacion crearReporteRamoParalelo(
            Map.Entry<Ramo, List<Cotizacion>> entry) {

        return new ReporteRamoCotizacion(
                entry.getKey(),
                generarReporteRangosParalelo(entry.getValue())
        );
    }

    private List<ReporteRangoPrima> generarReporteRangosSecuencial(
            List<Cotizacion> cotizaciones) {

        return cotizaciones.stream()
                .collect(
                        Collectors.groupingBy(
                                Cotizacion::obtenerRangoPrima,
                                Collectors.counting()
                        )
                )
                .entrySet()
                .stream()
                .map(entry ->
                        new ReporteRangoPrima(
                                entry.getKey().name(),
                                entry.getValue().intValue()
                        ))
                .toList();
    }

    private List<ReporteRangoPrima> generarReporteRangosParalelo(
            List<Cotizacion> cotizaciones) {

        return cotizaciones.parallelStream()
                .collect(
                        Collectors.groupingBy(
                                Cotizacion::obtenerRangoPrima,
                                Collectors.counting()
                        )
                )
                .entrySet()
                .stream()
                .map(entry ->
                        new ReporteRangoPrima(
                                entry.getKey().name(),
                                entry.getValue().intValue()
                        ))
                .toList();
    }
}