package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.validacion.ValidadorCotizacion;
import com.nicky.model.vehiculo.Vehiculo;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public class CotizarVehiculoUseCase {
    private final Function<Cotizacion, Cotizacion> motorRecargos;
    private final CotizacionPort cotizacionPort;
    private final BigDecimal tasaBase;

    public CotizarVehiculoUseCase(Function<Cotizacion, Cotizacion> motorRecargos, CotizacionPort cotizacionPort, BigDecimal tasaBase) {
        this.motorRecargos = motorRecargos;
        this.cotizacionPort = cotizacionPort;
        this.tasaBase = tasaBase;
    }

    public Mono<Resultado<Cotizacion>> ejecutar(Cliente cliente, Vehiculo vehiculo, LocalDate fecha) {
        BigDecimal primaBase = vehiculo.valorComercial().multiply(tasaBase);
        Cotizacion inicial = Cotizacion.inicial(cliente, vehiculo, fecha, primaBase);

        return validarNoExisteCotizacion(vehiculo)
                .flatMap(vehiculoResultado ->
                        switch (vehiculoResultado) {
                            case Resultado.Error<Vehiculo> error -> Mono.just(Resultado.error(error.motivos()));
                            case Resultado.Ok<Vehiculo> vehiculoOk -> guardarSiEsValida(inicial);
                        }
                );
    }

    private Mono<Resultado<Cotizacion>> guardarSiEsValida(Cotizacion cotizacion) {
        return switch (ValidadorCotizacion.validar(cotizacion)) {
            case Resultado.Error<Cotizacion> error -> Mono.just(Resultado.error(error.motivos()));

            case Resultado.Ok<Cotizacion> ok -> cotizacionPort.guardar(
                            motorRecargos.apply(ok.valor()))
                    .map(Resultado::ok);
        };
    }

    private Mono<Resultado<Vehiculo>> validarNoExisteCotizacion(Vehiculo vehiculo) {
        return cotizacionPort.buscarPorPlacaVehiculo(vehiculo.placa())
                .hasElement()
                .flatMap(existe -> existe
                        ? Mono.just(Resultado.error(List.of("Ya existe una cotización para la placa " + vehiculo.placa())))
                        : Mono.just(Resultado.ok(vehiculo))
                );
    }
}
