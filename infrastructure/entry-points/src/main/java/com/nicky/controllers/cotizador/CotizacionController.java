package com.nicky.controllers.cotizador;

import com.nicky.controllers.cotizador.dto.CrearCotizacionDto;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.cotizacion.ReporteRamoCotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;
import com.nicky.usecase.cotizador.CotizarVehiculoUseCase;
import com.nicky.usecase.cotizador.ObtenerCotizacionesUseCase;
import com.nicky.usecase.cotizador.ObtenerReporteCotizacionesUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

@RestController
@RequestMapping("/api/v1/cotizaciones")
public class CotizacionController {

    private final CotizarVehiculoUseCase cotizarVehiculoUseCase;
    private final ObtenerReporteCotizacionesUseCase obtenerReporteCotizacionesUseCase;
    private final ObtenerCotizacionesUseCase obtenerCotizacionesUseCase;

    public CotizacionController(CotizarVehiculoUseCase cotizarVehiculoUseCase,
                                ObtenerReporteCotizacionesUseCase obtenerReporteCotizacionesUseCase,
                                ObtenerCotizacionesUseCase obtenerCotizacionesUseCase
    ) {
        this.cotizarVehiculoUseCase = cotizarVehiculoUseCase;
        this.obtenerReporteCotizacionesUseCase = obtenerReporteCotizacionesUseCase;
        this.obtenerCotizacionesUseCase = obtenerCotizacionesUseCase;
    }

    @GetMapping("")
    public ResponseEntity<List<Cotizacion>> obtenerTodos() {
        Flux<Cotizacion> cotizacionFlux = this.obtenerCotizacionesUseCase.ejecutar()
                .log()
                .take(5);

        // Adaptación temporal para Spring MVC.
        // Cuando la API migre a WebFlux el controlador devolverá Flux<ReporteRamoCotizacion>.
        List<Cotizacion> cotizaciones = cotizacionFlux.collectList().block();
        return ResponseEntity.ok(cotizaciones);
    }

    @GetMapping("/reporte")
    public ResponseEntity<List<ReporteRamoCotizacion>> obtenerReporte() {
        Flux<ReporteRamoCotizacion> cotizacionFlux = this.obtenerReporteCotizacionesUseCase.ejecutar();

        // Adaptación temporal para Spring MVC.
        // Cuando la API migre a WebFlux el controlador devolverá Flux<ReporteRamoCotizacion>.
        List<ReporteRamoCotizacion> reporteRamoCotizacions = cotizacionFlux.collectList().block();
        return ResponseEntity.ok(reporteRamoCotizacions);
    }

    @PostMapping
    public ResponseEntity<Object> crearCotizacion(@RequestBody CrearCotizacionDto crearCotizacionDto) {
        Cliente cliente = buscarClientePorCedula.apply(crearCotizacionDto.cedula());
        Vehiculo vehiculo = buscarVehiculoPorPlaca.apply(crearCotizacionDto.placa());

        // Adaptación temporal para Spring MVC.
        // Cuando la API migre a WebFlux el controlador devolverá Flux<ReporteRamoCotizacion>.
        Resultado<Cotizacion> cotizacionResultado = this.cotizarVehiculoUseCase.ejecutar(cliente, vehiculo, crearCotizacionDto.fecha()).block();

        assert cotizacionResultado != null;
        return switch (cotizacionResultado) {
            case Resultado.Ok<Cotizacion>(var valor) -> ResponseEntity.status(HttpStatus.OK).body(valor);
            case Resultado.Error<Cotizacion>(var motivos) -> ResponseEntity.status(HttpStatus.CONFLICT).body(motivos);
        };
    }

    @GetMapping("/test-blockhound")
    public String test() {

        Mono.fromRunnable(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                })
                .subscribeOn(Schedulers.parallel())
                .block();

        return "ok";
    }

    @PostMapping("/masive-cotizaciones")
    public ResponseEntity<Object> ejecutarMasivamenteCotizaciones() {
        // Adaptación temporal para Spring MVC.
        // Cuando la API migre a WebFlux el controlador devolverá Flux<ReporteRamoCotizacion>.
        List<Resultado<Cotizacion>> cotizacionResultado = Flux.range(1, 100_000)
                .flatMap(i -> this.cotizarVehiculoUseCase.ejecutar(
                        new Cliente(
                                String.format("%06d", i),
                                "Cliente " + i,
                                LocalDate.of(1990, 1, 1)
                        ),
                        new Vehiculo(
                                generarPlaca(i),
                                "Mazda",
                                2022,
                                new BigDecimal("60000000"),
                                false
                        ),
                        LocalDate.now()
                )).toStream().toList();


        return ResponseEntity.ok(cotizacionResultado);
    }

    private String generarPlaca(int numero) {
        char primera = (char) ('A' + (numero / 676) % 26);
        char segunda = (char) ('A' + (numero / 26) % 26);
        char tercera = (char) ('A' + numero % 26);

        return String.format("%c%c%c%03d",
                primera,
                segunda,
                tercera,
                numero % 1000);
    }

    private final Function<String, Cliente> buscarClientePorCedula = cedula -> DataController.clientes.stream().filter(c -> c.cedula().equals(cedula)).findFirst().orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

    private final Function<String, Vehiculo> buscarVehiculoPorPlaca = placa -> DataController.vehiculos.stream().filter(v -> v.placa().equals(placa)).findFirst().orElseThrow(() -> new RuntimeException("Vehiculo no encontrado"));
}
