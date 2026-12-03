package com.nicky.model.shared;

import java.math.BigDecimal;

public final class Precondiciones {

    private Precondiciones() {
    }

    public static <T> T obligatorio(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }

        return valor;
    }

    public static String textoNoVacio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }

        return valor.strip();
    }

    public static BigDecimal positivo(BigDecimal valor, String campo) {
        if (obligatorio(valor, campo).signum() <= 0) {
            throw new IllegalArgumentException(campo + " debe ser mayor que 0");
        }

        return valor;
    }
}
