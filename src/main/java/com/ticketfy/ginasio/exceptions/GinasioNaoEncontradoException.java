package com.ticketfy.ginasio.exceptions;

public class GinasioNaoEncontradoException extends RuntimeException {

    public GinasioNaoEncontradoException(Long id) {
        super("Ginásio não encontrado com o id " + id);
    }
}