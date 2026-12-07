package com.nicky.gateway;

import com.nicky.model.cliente.Cliente;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface ClientePort {
    Mono<Cliente> buscarPorDocumento(String documento);
}
