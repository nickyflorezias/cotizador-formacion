package com.nicky.benchmark;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.cotizacion.ReporteRamoCotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;
import com.nicky.usecase.cotizador.ObtenerReporteCotizacionesUseCase;
import org.openjdk.jmh.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
public class ReporteCotizacionesBenchmark {

    private ObtenerReporteCotizacionesUseCase useCase;

    @Setup
    public void setup() {

        List<Cotizacion> cotizaciones = new ArrayList<>();

        for (int i = 0; i < 100_000; i++) {

            String cedula = String.format("%010d", i);
            Cliente cliente = new Cliente(
                    cedula,
                    "Cliente " + i,
                    LocalDate.now().minusYears(20 + (i % 40))
            );

            Vehiculo vehiculo = new Vehiculo(
                    "AAA" + (100 + (i % 900)),
                    "Mazda",
                    2000 + (i % 25),
                    BigDecimal.valueOf(50_000_000L + i * 1_000L),
                    i % 2 == 0
            );

            Cotizacion cotizacion = Cotizacion.inicial(
                    cliente,
                    vehiculo,
                    LocalDate.now(),
                    new BigDecimal("200000")
            );

            cotizaciones.add(cotizacion);
        }

        System.out.println("TAMAÑO DE COTIZACIONES = " + cotizaciones.size());

        CotizacionPort cotizacionPort = new CotizacionPort() {

            @Override
            public Cotizacion guardar(Cotizacion cotizacion) {
                return cotizacion;
            }

            @Override
            public List<Cotizacion> obtenerTodos() {
                return cotizaciones;
            }

            @Override
            public Optional<Cotizacion> buscarPorPlacaVehiculo(String placa) {
                return Optional.empty();
            }
        };

        useCase = new ObtenerReporteCotizacionesUseCase(cotizacionPort);
    }

    @Benchmark
    public Resultado<List<ReporteRamoCotizacion>> reporteSecuencial() {
        return useCase.ejecutarSecuencial();
    }

    @Benchmark
    public Resultado<List<ReporteRamoCotizacion>> reporteParalelo() {
        return useCase.ejecutarParalelo();
    }
}
