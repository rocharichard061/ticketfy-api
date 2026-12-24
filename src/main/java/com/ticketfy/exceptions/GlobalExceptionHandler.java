package com.ticketfy.exceptions;

import com.ticketfy.ginasio.exceptions.GinasioJaExisteException;
import com.ticketfy.ginasio.exceptions.GinasioNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;
import java.util.List;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GinasioNaoEncontradoException.class)
    public ProblemDetail tratarGinasioNaoEncontrado(GinasioNaoEncontradoException exception) {
        ProblemDetail problema = ProblemDetail.
                forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problema.setTitle("Ginásio não Encontrado");
        return problema;
    }

    @ExceptionHandler(GinasioJaExisteException.class)
    public ProblemDetail tratarGinasioJaExistente(GinasioJaExisteException exception) {
        ProblemDetail problema = ProblemDetail.
                forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problema.setTitle("Ginásio já existe");
        return problema;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarCamposInvalidos(MethodArgumentNotValidException exception) {

        List<String> erros = exception.getBindingResult().
                getFieldErrors().
                stream().
                map(erro -> erro.getField() + ": " + erro.getDefaultMessage()).
                toList();

        ProblemDetail problema = ProblemDetail.
                forStatusAndDetail(HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos");
        problema.setTitle("Dados Inválidos");

        problema.setProperty("erros", erros);
        return problema;
    }


}
