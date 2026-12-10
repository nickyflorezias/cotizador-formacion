package com.nicky.model.aseguradora;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.recargo.MotorRecargos;
import com.nicky.model.reglaRecargo.ReglaRecargo;
import com.nicky.model.vehiculo.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public record Aseguradora(
        Long id,
        String nombre,
        BigDecimal tasaBase,
        List<ReglaRecargo> reglas
) {
    public Cotizacion cotizar(Cliente cliente, Vehiculo vehiculo, LocalDate fecha) {
        BigDecimal primaBase = vehiculo.valorComercial().multiply(tasaBase);
        Cotizacion inicial = Cotizacion.inicial(cliente, vehiculo, fecha, primaBase, id);
        return motor().apply(inicial);
    }

    private Function<Cotizacion, Cotizacion> motor() {
        return MotorRecargos.componer(reglas.stream().map(ReglaRecargo::aFunction).toList());
    }
}
