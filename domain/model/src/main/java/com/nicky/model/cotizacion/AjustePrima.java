package com.nicky.model.cotizacion;

import com.nicky.model.shared.Dinero;
import static com.nicky.model.shared.Precondiciones.textoNoVacio;
import static com.nicky.model.shared.Precondiciones.obligatorio;

import java.math.BigDecimal;

public record AjustePrima(String concepto, BigDecimal monto) {
    public AjustePrima {
        concepto = textoNoVacio(concepto, "concepto");
        monto = Dinero.redondear(obligatorio(monto, "monto"));
    }
}
