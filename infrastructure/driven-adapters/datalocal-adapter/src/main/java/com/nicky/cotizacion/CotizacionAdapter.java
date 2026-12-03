package com.nicky.cotizacion;

import com.nicky.gateway.CotizacionPort;
import com.nicky.model.cotizacion.Cotizacion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CotizacionAdapter implements CotizacionPort {
    public static List<Cotizacion> cotizaciones = new ArrayList<>();

    @Override
    public Cotizacion guardar(Cotizacion cotizacion) {
        cotizaciones.add(cotizacion);
        return cotizacion;
    }

    @Override
    public List<Cotizacion> obtenerTodos() {
        return cotizaciones;
    }

    @Override
    public Optional<Cotizacion> buscarPorPlacaVehiculo(String placa) {
        return cotizaciones.stream()
                .filter(cotizacion -> cotizacion.vehiculo().placa().equals(placa))
                .findFirst();
    }
}
