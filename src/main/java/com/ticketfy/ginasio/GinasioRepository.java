package com.ticketfy.ginasio;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GinasioRepository  extends JpaRepository <Ginasio, Long> {


    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);
}
