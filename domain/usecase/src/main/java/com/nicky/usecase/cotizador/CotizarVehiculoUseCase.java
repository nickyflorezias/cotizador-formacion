package com.nicky.usecase.cotizador;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.validacion.Resultado;
import com.nicky.model.validacion.ValidadorCotizacion;
import com.nicky.model.vehiculo.Vehiculo;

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

    public Resultado<Cotizacion> ejecutar(Cliente cliente, Vehiculo vehiculo, LocalDate fecha) {
        BigDecimal primaBase = vehiculo.valorComercial().multiply(tasaBase);
        Cotizacion inicial = Cotizacion.inicial(cliente, vehiculo, fecha, primaBase);

        return validarNoExisteCotizacion(vehiculo)
                .flatMap(ignored ->
                        ValidadorCotizacion.validar(inicial)
                                .map(motorRecargos)
                                .map(cotizacionPort::guardar)
                );
    }

    private Resultado<Vehiculo> validarNoExisteCotizacion(Vehiculo vehiculo) {
        return cotizacionPort.buscarPorPlacaVehiculo(vehiculo.placa()).isPresent()
                ? Resultado.error(List.of(
                "Ya existe una cotización para la placa " + vehiculo.placa()))
                : Resultado.ok(vehiculo);
    }
}
