package com.nicky.usecase;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.vehiculo.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Ejemplos {
    public static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    private Ejemplos() {
    }

    public static Cliente clienteDeEdad(int edad) {
        return new Cliente("1020304050", "Ana Perez", HOY.minusYears(edad));
    }

    public static Vehiculo vehiculo(int anio, String valorComercial) {
        return new Vehiculo(
                "ABC123", "Mazda", anio, new BigDecimal(valorComercial), true
        );
    }

    public static Vehiculo vehiculoNoBlindado(int anio, String valorComercial) {
        return new Vehiculo(
                "ABC123", "Mazda", anio, new BigDecimal(valorComercial), false
        );
    }

    public static Cotizacion cotizacion(int edadCliente, int anioVehiculo, String valorComercial, String primaBase) {
        return Cotizacion.inicial(
                clienteDeEdad(edadCliente),
                vehiculo(anioVehiculo, valorComercial),
                HOY,
                new BigDecimal(primaBase),
                1L
        );
    }

    public static Cotizacion cotizacionNoBlindado(int edadCliente, int anioVehiculo, String valorComercial, String primaBase) {
        return Cotizacion.inicial(
                clienteDeEdad(edadCliente),
                vehiculoNoBlindado(anioVehiculo, valorComercial),
                HOY,
                new BigDecimal(primaBase),
                1L
        );
    }
}
