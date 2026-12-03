package com.nicky.controllers.cotizador.dto;

import java.time.LocalDate;

public record CrearCotizacionDto(
        String cedula,
        String placa,
        LocalDate fecha
) {

}
