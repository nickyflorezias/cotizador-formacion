package com.nicky.controllers.cotizador;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.vehiculo.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DataController {
    private DataController() {
    }

    public static List<Cliente> clientes = List.of(new Cliente(
            "1013456988",
            "Nicky Florez",
            LocalDate.of(2004, 9, 4)
    ), new Cliente(
            "1036642887",
            "Edison Florez",
            LocalDate.of(1992, 11, 3)
    ));
    public static List<Vehiculo> vehiculos = List.of(new Vehiculo(
            "ABC123",
            "Hero",
            2022,
            new BigDecimal(6000000),
            false
    ), new Vehiculo(
            "AAA999",
            "Chevrolet",
            2026,
            new BigDecimal(600000000),
            true
    ));
}
