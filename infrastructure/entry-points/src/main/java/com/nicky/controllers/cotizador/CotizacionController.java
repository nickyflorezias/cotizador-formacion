package com.nicky.controllers.cotizador;

import com.nicky.controllers.cotizador.dto.CrearCotizacionDto;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.vehiculo.Vehiculo;
import com.nicky.usecase.cotizador.CotizarVehiculoUseCase;
import com.nicky.usecase.cotizador.ObtenerReporteCotizacionesUseCase;
import com.nicky.usecase.cotizador.TipoReporte;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.function.Function;

@RestController
@RequestMapping("/api/v1/cotizaciones")
public class CotizacionController {

    private final CotizarVehiculoUseCase cotizarVehiculoUseCase;
    private final ObtenerReporteCotizacionesUseCase obtenerReporteCotizacionesUseCase;

    public CotizacionController(CotizarVehiculoUseCase cotizarVehiculoUseCase, ObtenerReporteCotizacionesUseCase obtenerReporteCotizacionesUseCase) {
        this.cotizarVehiculoUseCase = cotizarVehiculoUseCase;
        this.obtenerReporteCotizacionesUseCase = obtenerReporteCotizacionesUseCase;
    }

    @GetMapping("/reporte/secuencial")
    public ResponseEntity<?> obtenerReporteSecuencial() {
        return ResponseEntity.ok(this.obtenerReporteCotizacionesUseCase.ejecutarSecuencial());
    }

    @GetMapping("/reporte/paralelo")
    public ResponseEntity<?> obtenerReporteParalelo() {
        return ResponseEntity.ok(this.obtenerReporteCotizacionesUseCase.ejecutarParalelo());
    }

    @PostMapping
    public ResponseEntity<?> execute(@RequestBody CrearCotizacionDto crearCotizacionDto) {
        Cliente cliente = buscarClientePorCedula.apply(crearCotizacionDto.cedula());
        Vehiculo vehiculo = buscarVehiculoPorPlaca.apply(crearCotizacionDto.placa());

        Resultado<Cotizacion> cotizacionResultado = this.cotizarVehiculoUseCase.ejecutar(cliente, vehiculo, crearCotizacionDto.fecha());
        if (cotizacionResultado instanceof Resultado.Ok<Cotizacion>) {

            System.out.println("PRIMA TOTAL = " + ((Resultado.Ok<Cotizacion>) cotizacionResultado).valor().obtenerPrimaTotal());
            System.out.println("AJUSTES TOTAL = " + ((Resultado.Ok<Cotizacion>) cotizacionResultado).valor().obtenerTotalAjustes());
            System.out.println("RANGO PRIMA = " + ((Resultado.Ok<Cotizacion>) cotizacionResultado).valor().obtenerRangoPrima());

            return ResponseEntity.status(HttpStatus.OK).body(((Resultado.Ok<Cotizacion>) cotizacionResultado).valor());
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }

    private final Function<String, Cliente> buscarClientePorCedula = (cedula) -> DataController.clientes.stream()
            .filter(c -> c.cedula().equals(cedula))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

    private final Function<String, Vehiculo> buscarVehiculoPorPlaca = (placa) -> DataController.vehiculos.stream()
            .filter(v -> v.placa().equals(placa))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Vehiculo no encontrado"));
}
