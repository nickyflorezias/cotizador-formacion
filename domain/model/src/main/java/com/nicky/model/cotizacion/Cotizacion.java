package com.nicky.model.cotizacion;

import com.nicky.model.cliente.Cliente;
import com.nicky.model.enums.Ramo;
import com.nicky.model.enums.RangoPrima;
import com.nicky.model.shared.Dinero;
import com.nicky.model.vehiculo.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static com.nicky.model.shared.Precondiciones.obligatorio;
import static com.nicky.model.shared.Precondiciones.positivo;

public record Cotizacion(
        Cliente cliente,
        Vehiculo vehiculo,
        LocalDate fecha,
        BigDecimal primaBase,
        List<AjustePrima> ajustes,
        Ramo ramo
) {

    private static final BigDecimal LIMITE_BAJA =
            BigDecimal.valueOf(1_000_000);

    private static final BigDecimal LIMITE_MEDIA =
            BigDecimal.valueOf(3_000_000);

    public Cotizacion {
        primaBase = Dinero.redondear(positivo(primaBase, "primaBase"));

        ajustes = List.copyOf(obligatorio(ajustes, "ajustes"));
    }

    public static Cotizacion inicial(Cliente cliente, Vehiculo vehiculo, LocalDate fecha, BigDecimal primaBase) {
        return new Cotizacion(cliente, vehiculo, fecha, primaBase, List.of(), Ramo.VEHICULOS);
    }

    public Cotizacion conAjuste(AjustePrima ajuste) {
        List<AjustePrima> nuevos = Stream.concat(ajustes.stream(), Stream.of(obligatorio(ajuste, "ajuste"))).toList();
        return new Cotizacion(cliente, vehiculo, fecha, primaBase, nuevos, ramo);
    }

    public int edadCliente() {
        return cliente.edadEn(fecha);
    }

    public int antiguedadVehiculo() {
        return fecha.getYear() - vehiculo.anio();
    }

    public BigDecimal obtenerTotalAjustes() {
        return ajustes.stream()
                .map(AjustePrima::monto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal obtenerPrimaTotal() {
        return primaBase.add(obtenerTotalAjustes());
    }

    public RangoPrima obtenerRangoPrima() {
        BigDecimal primaTotal = obtenerPrimaTotal();

        if (primaTotal.compareTo(LIMITE_BAJA) <= 0) {
            return RangoPrima.BAJA;
        }

        if (primaTotal.compareTo(LIMITE_MEDIA) <= 0) {
            return RangoPrima.MEDIA;
        }

        return RangoPrima.ALTA;
    }

    @Override
    public String toString() {
        return "Cotizacion{" +
                "cliente=" + cliente +
                ", vehiculo=" + vehiculo +
                ", fecha=" + fecha +
                ", primaBase=" + primaBase +
                ", ajustes=" + ajustes +
                ", ramo=" + ramo +
                '}';
    }
}
