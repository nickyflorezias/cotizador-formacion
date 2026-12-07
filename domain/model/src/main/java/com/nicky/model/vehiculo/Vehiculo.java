package com.nicky.model.vehiculo;

import com.nicky.model.shared.Dinero;
import static com.nicky.model.shared.Precondiciones.textoNoVacio;
import static com.nicky.model.shared.Precondiciones.positivo;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public record Vehiculo(String placa, String marca, int anio, BigDecimal valorComercial, Boolean blindado) {
    private static final Pattern placaPattern = Pattern.compile("[A-Z]{3}\\d{3}");

    private static final int ANIO_MINIMO = 1950;

    public Vehiculo {
        placa = textoNoVacio(placa, "placa");
        if (!placaPattern.matcher(placa).matches()) {
            throw new IllegalArgumentException("placa debe tener formato ABC123");
        }
        marca = textoNoVacio(marca, "marca");
        if (anio < ANIO_MINIMO) {
            throw new IllegalArgumentException("anio debe ser " + ANIO_MINIMO + " o posterior");
        }
        valorComercial = Dinero.redondear(positivo(valorComercial, "valorComercial"));
    }
}
