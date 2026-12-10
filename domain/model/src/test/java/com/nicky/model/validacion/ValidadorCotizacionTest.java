package com.nicky.model.validacion;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.nicky.model.Ejemplos;
import com.nicky.model.cotizacion.AjustePrima;
import com.nicky.model.cotizacion.Cotizacion;
import com.nicky.model.enums.Ramo;
import org.junit.jupiter.api.Test;

import static com.nicky.model.validacion.Resultado.*;

class ValidadorCotizacionTest {

    @Test
    void debeAceptarCotizacionValida() {
        Cotizacion cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(22), Ejemplos.vehiculoNoBlindado(2022, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );

        Resultado<Cotizacion> resultado = ValidadorCotizacion.validar(cotizacion);

        assertInstanceOf(Ok.class, resultado);
    }

    @Test
    void debeLanzarExceptionCuandoNoHayMotivos() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Resultado.Error<>(List.of())
        );
    }

    @Test
    void debeRechazarClienteMenorDeEdad() {
        Cotizacion cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(17), Ejemplos.vehiculoNoBlindado(2022, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );

        Resultado<Cotizacion> resultado = ValidadorCotizacion.validar(cotizacion);

        assertInstanceOf(Resultado.Error.class, resultado);

        Resultado.Error<Cotizacion> error = (Resultado.Error<Cotizacion>) resultado;

        assertEquals(
                List.of("El cliente debe ser mayor de edad"),
                error.motivos()
        );
    }

    @Test
    void debeRechazarVehiculoMuyAntiguo() {
        Cotizacion cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(22), Ejemplos.vehiculoNoBlindado(1951, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );

        Resultado<Cotizacion> resultado = ValidadorCotizacion.validar(cotizacion);

        assertInstanceOf(Resultado.Error.class, resultado);

        Resultado.Error<Cotizacion> error = (Resultado.Error<Cotizacion>) resultado;

        assertEquals(
                List.of("El vehiculo supera los años de antiguedad"),
                error.motivos()
        );
    }

    @Test
    void debeRetornarTodosLosErroresCuandoFallenVariasReglas() {
        Cotizacion cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(17), Ejemplos.vehiculoNoBlindado(1951, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );
        Resultado<Cotizacion> resultado = ValidadorCotizacion.validar(cotizacion);

        assertInstanceOf(Resultado.Error.class, resultado);

        Resultado.Error<Cotizacion> error = (Resultado.Error<Cotizacion>) resultado;

        assertEquals(
                List.of(
                        "El cliente debe ser mayor de edad",
                        "El vehiculo supera los años de antiguedad"
                ),
                error.motivos()
        );
    }

    @Test
    void debePermitirValidarConReglasPersonalizadas() {
        Cotizacion cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(22), Ejemplos.vehiculoNoBlindado(2022, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );

        ReglaValidacion regla = ReglaValidacion.rechazarSi(
                c -> true,
                "Regla personalizada"
        );

        Resultado<Cotizacion> resultado =
                ValidadorCotizacion.validar(cotizacion, List.of(regla));

        assertInstanceOf(Resultado.Error.class, resultado);

        Resultado.Error<Cotizacion> error = (Resultado.Error<Cotizacion>) resultado;

        assertEquals(
                List.of("Regla personalizada"),
                error.motivos()
        );
    }

    @Test
    void debeAceptarCuandoNoHayReglas() {
        Cotizacion cotizacion = new Cotizacion(
                Ejemplos.clienteDeEdad(22), Ejemplos.vehiculoNoBlindado(2022, "60000000"), LocalDate.now(), new BigDecimal(61800000), List.of(
                new AjustePrima("Vehiculo blindado", new BigDecimal(70000)),
                new AjustePrima("Vehiculo nuevo", new BigDecimal(120000))
        ),
                Ramo.VEHICULOS,
                1L
        );

        Resultado<Cotizacion> resultado =
                ValidadorCotizacion.validar(cotizacion, List.of());

        assertInstanceOf(Ok.class, resultado);
    }
}