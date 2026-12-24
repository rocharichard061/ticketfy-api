package com.ticketfy.ginasio;

import com.ticketfy.ginasio.dto.GinasioRequest;
import com.ticketfy.ginasio.dto.GinasioResponse;
import com.ticketfy.ginasio.exceptions.GinasioJaExisteException;
import com.ticketfy.ginasio.exceptions.GinasioNaoEncontradoException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GinasioService {

    private final GinasioRepository ginasioRepository;


    @Transactional
    public GinasioResponse criarGinasio(GinasioRequest request) {
        Ginasio ginasio = new Ginasio(request.nome(), request.cidade());

        if (ginasioRepository.existsByNome(ginasio.getNome())) {
            throw new GinasioJaExisteException(ginasio.getNome());
        }

        Ginasio salvo = ginasioRepository.save(ginasio);
        return new GinasioResponse(salvo.getId(), salvo.getNome(), salvo.getCidade());
    }


    @Transactional(readOnly = true)
    public GinasioResponse buscarGinasioPeloId(long id) {
        Ginasio ginasio = ginasioRepository.findById(id).orElseThrow(
                () -> new GinasioNaoEncontradoException(id));
        return new GinasioResponse(ginasio.getId(), ginasio.getNome(), ginasio.getCidade());
    }

    @Transactional(readOnly = true)
    public List<GinasioResponse> listarGinasios() {
        return ginasioRepository.findAll().
                stream().
                map(ginasio -> new GinasioResponse(ginasio.getId(), ginasio.getNome(), ginasio.getCidade())).
                toList();
    }
    @Transactional
    public GinasioResponse editarGinasio(Long id, GinasioRequest request) {
       Ginasio ginasio = ginasioRepository.findById(id).
               orElseThrow(() -> new GinasioNaoEncontradoException(id));

       String novoNome = request.nome().strip();
       if(ginasioRepository.existsByNomeAndIdNot(novoNome, id)) {
           throw new GinasioJaExisteException(novoNome);
       }

       ginasio.atualizar(novoNome, request.cidade());

       return new GinasioResponse(ginasio.getId(),ginasio.getNome(),ginasio.getCidade());
    }

    @Transactional
    public void deletarGinasio(Long id) {
        Ginasio ginasio = ginasioRepository.findById(id).
                orElseThrow(() -> new GinasioNaoEncontradoException(id));
         ginasioRepository.delete(ginasio);
    }

}