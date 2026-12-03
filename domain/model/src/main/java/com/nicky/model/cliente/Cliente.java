package com.nicky.model.cliente;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

import static com.nicky.model.shared.Precondiciones.textoNoVacio;
import static com.nicky.model.shared.Precondiciones.obligatorio;

public record Cliente(String cedula, String nombre, LocalDate fechaNacimiento) {
    private static final Pattern CEDULA = Pattern.compile("\\d{6,10}");

    public Cliente {
        cedula = textoNoVacio(cedula, "cedula");
        if(!CEDULA.matcher(cedula).matches()){
            throw new IllegalArgumentException("cedula debe tener entre 6 y 10 digitos.");
        }
        nombre = textoNoVacio(nombre, "nombre");
        fechaNacimiento = obligatorio(fechaNacimiento, "fechaNacimiento");
    }

    public int edadEn(LocalDate fecha) {
        return Period.between(fechaNacimiento, fecha).getYears();
    }
}
