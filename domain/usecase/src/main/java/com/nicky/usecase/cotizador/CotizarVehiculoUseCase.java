package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.gateway.TarifadorPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.validacion.ValidadorCotizacion;
import com.nicky.model.vehiculo.Vehiculo;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

public class CotizarVehiculoUseCase {
    private final CotizacionPort cotizacionPort;
    private final TarifadorPort tarifadorPort;

    public CotizarVehiculoUseCase(CotizacionPort cotizacionPort,
                                  TarifadorPort tarifadorPort
    ) {
        this.cotizacionPort = cotizacionPort;
        this.tarifadorPort = tarifadorPort;
    }

    public Mono<Resultado<Cotizacion>> ejecutar(Cliente cliente, Vehiculo vehiculo, LocalDate fecha) {
        return validarNoExisteCotizacion(vehiculo)
                .flatMap(vehiculoResultado ->
                        switch (vehiculoResultado) {
                            case Resultado.Error<Vehiculo>(var motivos) -> Mono.just(Resultado.error(motivos));
                            case Resultado.Ok<Vehiculo> vehiculoOk ->
                                    this.tarifadorPort.cotizarTodas(cliente, vehiculo, fecha)
                                            .reduce((actual, candidato) -> actual.obtenerPrimaTotal()
                                                    .compareTo(candidato.obtenerPrimaTotal()) <= 0 ? actual : candidato)
                                            .flatMap(this::guardarSiEsValida)
                                            .switchIfEmpty(
                                                    Mono.just(Resultado.error(
                                                            List.of("No fue posible obtener cotizaciones de ninguna aseguradora")))
                                            );

                        }
                );
    }

    private Mono<Resultado<Cotizacion>> guardarSiEsValida(Cotizacion cotizacion) {
        return switch (ValidadorCotizacion.validar(cotizacion)) {
            case Resultado.Error<Cotizacion>(var motivos) -> Mono.just(Resultado.error(motivos));

            case Resultado.Ok<Cotizacion>(var valor) -> cotizacionPort.guardar(valor)
                    .map(Resultado::ok);
        };
    }

    private Mono<Resultado<Vehiculo>> validarNoExisteCotizacion(Vehiculo vehiculo) {
        return cotizacionPort.buscarPorPlacaVehiculo(vehiculo.placa())
                .hasElement()
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.just(Resultado.error(List.of("Ya existe una cotización para la placa " + vehiculo.placa())))
                        : Mono.just(Resultado.ok(vehiculo))
                );
    }
}
