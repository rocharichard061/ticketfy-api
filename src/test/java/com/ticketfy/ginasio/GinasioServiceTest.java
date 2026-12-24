package com.ticketfy.ginasio;

import com.ticketfy.ginasio.dto.GinasioRequest;
import com.ticketfy.ginasio.dto.GinasioResponse;
import com.ticketfy.ginasio.exceptions.GinasioJaExisteException;
import com.ticketfy.ginasio.exceptions.GinasioNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GinasioServiceTest {

    @Mock
    private GinasioRepository ginasioRepository;

    @InjectMocks
    private GinasioService ginasioService;

    // ---------- criar ----------

    @Test
    void deveCriarGinasio() {
        GinasioRequest request = new GinasioRequest("Chase Center", "San Francisco");
        when(ginasioRepository.existsByNome("Chase Center")).thenReturn(false);
        when(ginasioRepository.save(any(Ginasio.class)))
                .thenAnswer(chamada -> chamada.getArgument(0));

        GinasioResponse response = ginasioService.criarGinasio(request);

        assertEquals("Chase Center", response.nome());
        assertEquals("San Francisco", response.cidade());
        verify(ginasioRepository).save(any(Ginasio.class));
    }

    @Test
    void naoDeveCriarGinasioComNomeRepetido() {
        GinasioRequest request = new GinasioRequest("Chase Center", "San Francisco");
        when(ginasioRepository.existsByNome("Chase Center")).thenReturn(true);

        assertThrows(GinasioJaExisteException.class,
                () -> ginasioService.criarGinasio(request));

        verify(ginasioRepository, never()).save(any());
    }

    // ---------- buscar ----------

    @Test
    void deveBuscarGinasioPeloId() {
        Ginasio ginasio = new Ginasio("Chase Center", "San Francisco");
        when(ginasioRepository.findById(1L)).thenReturn(Optional.of(ginasio));

        GinasioResponse response = ginasioService.buscarGinasioPeloId(1L);

        assertEquals("Chase Center", response.nome());
        assertEquals("San Francisco", response.cidade());
    }

    @Test
    void deveLancarErroAoBuscarGinasioQueNaoExiste() {
        when(ginasioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(GinasioNaoEncontradoException.class,
                () -> ginasioService.buscarGinasioPeloId(999L));
    }

    // ---------- listar ----------

    @Test
    void deveListarGinasios() {
        when(ginasioRepository.findAll()).thenReturn(List.of(
                new Ginasio("Chase Center", "San Francisco"),
                new Ginasio("Kaseya Center", "Miami")));

        List<GinasioResponse> response = ginasioService.listarGinasios();

        assertEquals(2, response.size());
        assertEquals("Chase Center", response.get(0).nome());
        assertEquals("Kaseya Center", response.get(1).nome());
    }

    // ---------- editar ----------

    @Test
    void deveEditarGinasio() {
        Ginasio ginasio = new Ginasio("Staples Center", "Los Angeles");
        GinasioRequest request = new GinasioRequest("Crypto.com Arena", "Los Angeles");
        when(ginasioRepository.findById(1L)).thenReturn(Optional.of(ginasio));
        when(ginasioRepository.existsByNomeAndIdNot("Crypto.com Arena", 1L)).thenReturn(false);

        GinasioResponse response = ginasioService.editarGinasio(1L, request);

        assertEquals("Crypto.com Arena", response.nome());
        assertEquals("Crypto.com Arena", ginasio.getNome());
    }

    @Test
    void naoDeveEditarComNomeDeOutroGinasio() {
        Ginasio ginasio = new Ginasio("Chase Center", "San Francisco");
        GinasioRequest request = new GinasioRequest("Kaseya Center", "Miami");
        when(ginasioRepository.findById(1L)).thenReturn(Optional.of(ginasio));
        when(ginasioRepository.existsByNomeAndIdNot("Kaseya Center", 1L)).thenReturn(true);

        assertThrows(GinasioJaExisteException.class,
                () -> ginasioService.editarGinasio(1L, request));

        assertEquals("Chase Center", ginasio.getNome());
    }

    @Test
    void deveLancarErroAoEditarGinasioQueNaoExiste() {
        GinasioRequest request = new GinasioRequest("Chase Center", "San Francisco");
        when(ginasioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(GinasioNaoEncontradoException.class,
                () -> ginasioService.editarGinasio(999L, request));
    }

    // ---------- deletar ----------

    @Test
    void deveDeletarGinasio() {
        Ginasio ginasio = new Ginasio("Chase Center", "San Francisco");
        when(ginasioRepository.findById(1L)).thenReturn(Optional.of(ginasio));

        ginasioService.deletarGinasio(1L);

        verify(ginasioRepository).delete(ginasio);
    }

    @Test
    void deveLancarErroAoDeletarGinasioQueNaoExiste() {
        when(ginasioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(GinasioNaoEncontradoException.class,
                () -> ginasioService.deletarGinasio(999L));

        verify(ginasioRepository, never()).delete(any());
    }
}