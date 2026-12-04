package com.nicky.gateway;

import com.nicky.model.cliente.Cliente;

import java.util.Optional;

public interface ClientePort {
    Optional<Cliente> buscarPorDocumentoFuncional(String documento);
    Cliente buscarPorDocumentoImperativo(String documento);
}
