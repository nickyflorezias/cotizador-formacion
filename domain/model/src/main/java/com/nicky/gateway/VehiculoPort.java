package com.nicky.gateway;

import com.nicky.model.vehiculo.Vehiculo;

import java.util.Optional;

public interface VehiculoPort {
    Optional<Vehiculo> buscarPorPlacaFuncional(String placa);

    Vehiculo buscarPorPlacaImperativo(String placa);
}
