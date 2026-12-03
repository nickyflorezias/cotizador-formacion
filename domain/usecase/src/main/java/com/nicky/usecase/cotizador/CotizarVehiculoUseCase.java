package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.validacion.ValidadorCotizacion;
import com.nicky.model.vehiculo.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Function;

public class CotizarVehiculoUseCase {
    static final BigDecimal TASA_BASE = new BigDecimal("0.3");

    private final Function<Cotizacion, Cotizacion> motorRecargos;
    private final CotizacionPort cotizacionPort;

    public CotizarVehiculoUseCase(Function<Cotizacion, Cotizacion> motorRecargos, CotizacionPort cotizacionPort) {
        this.motorRecargos = motorRecargos;
        this.cotizacionPort = cotizacionPort;
    }

    public Resultado<Cotizacion> ejecutar(Cliente cliente, Vehiculo vehiculo, LocalDate fecha) {
        BigDecimal primaBase = vehiculo.valorComercial().multiply(TASA_BASE);
        Cotizacion inicial = Cotizacion.inicial(cliente, vehiculo, fecha, primaBase);

        validarteCotizacionAnteriorVehiculo(vehiculo.placa());

        return switch (ValidadorCotizacion.validar(inicial)) {
            case Resultado.Ok<Cotizacion>(var cotizacion) -> {
                Cotizacion cotizacionResultado = this.cotizacionPort.guardar(motorRecargos.apply(cotizacion));
                yield new Resultado.Ok<>(cotizacionResultado);
            }

            case Resultado.Error<Cotizacion>(var motivos) -> new Resultado.Error<>(motivos);
        };
    }

    private void validarteCotizacionAnteriorVehiculo(String placa) {
        this.cotizacionPort.buscarPorPlacaVehiculo(placa)
                .ifPresent(cotizacion -> {
                    throw new IllegalArgumentException("Ya existe una cotización para el vehículo con placa: " + placa);
                });
    }
}
