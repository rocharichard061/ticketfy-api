package com.ticketfy.ginasio;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "ginasio")
public class Ginasio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String cidade;


    public Ginasio(String nome, String cidade) {
        this.nome = validarTexto(nome, "nome");
        this.cidade = validarTexto(cidade, "cidade");
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório");
        }
        return valor.strip();
    }


    public void atualizar(String nome, String cidade) {
        this.nome = validarTexto(nome, "nome");
        this.cidade = validarTexto(cidade, "cidade");
    }


}
