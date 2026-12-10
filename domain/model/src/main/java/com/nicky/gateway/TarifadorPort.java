package com.nicky.gateway;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.vehiculo.Vehiculo;
import reactor.core.publisher.Flux;

import java.time.LocalDate;

public interface TarifadorPort {

    Flux<Cotizacion> cotizarTodas(
            Cliente cliente,
            Vehiculo vehiculo,
            LocalDate fecha);
}