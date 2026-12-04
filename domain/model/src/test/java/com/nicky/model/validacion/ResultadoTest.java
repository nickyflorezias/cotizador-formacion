package com.nicky.model.validacion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultadoTest {

    @Test
    void map_debeTransformarValorCuandoEsOk() {
        Resultado<Integer> resultado = Resultado.ok(10);
        Resultado<Integer> transformado =
                resultado.map(valor -> valor * 2);

        assertInstanceOf(Resultado.Ok.class, transformado);

        Resultado.Ok<Integer> ok =
                (Resultado.Ok<Integer>) transformado;

        assertEquals(20, ok.valor());
    }

    @Test
    void map_debePropagarErrorSinAplicarTransformacion() {

        Resultado<Integer> resultado =
                Resultado.error(List.of("Error"));

        Resultado<Integer> transformado =
                resultado.map(valor -> valor * 2);

        assertInstanceOf(Resultado.Error.class, transformado);

        Resultado.Error<Integer> error =
                (Resultado.Error<Integer>) transformado;

        assertEquals(
                List.of("Error"),
                error.motivos()
        );
    }

    @Test
    void flatMap_debeTransformarCuandoEsOk() {
        Resultado<Integer> resultado = Resultado.ok(10);

        Resultado<Integer> transformado =
                resultado.flatMap(valor ->
                        Resultado.ok(valor * 2));

        assertInstanceOf(Resultado.Ok.class, transformado);

        Resultado.Ok<Integer> ok =
                (Resultado.Ok<Integer>) transformado;

        assertEquals(20, ok.valor());
    }

    @Test
    void flatMap_debePropagarError() {

        Resultado<Integer> resultado =
                Resultado.error(List.of("Error"));

        Resultado<Integer> transformado =
                resultado.flatMap(valor ->
                        Resultado.ok(valor * 2));

        assertInstanceOf(Resultado.Error.class, transformado);
    }
}