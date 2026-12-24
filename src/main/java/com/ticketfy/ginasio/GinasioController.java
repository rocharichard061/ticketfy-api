package com.ticketfy.ginasio;

import com.ticketfy.ginasio.dto.GinasioRequest;
import com.ticketfy.ginasio.dto.GinasioResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ginasios")
@RequiredArgsConstructor
public class GinasioController {


    private final GinasioService ginasioService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GinasioResponse criar(@RequestBody @Valid GinasioRequest request) {
        return ginasioService.criarGinasio(request);
    }


    @GetMapping("/{id}")
    public GinasioResponse buscarPeloId(@PathVariable long id) {
        return ginasioService.buscarGinasioPeloId(id);
    }

    @GetMapping
    public List<GinasioResponse> listarGinasios() {
        return ginasioService.listarGinasios();
    }

    @PutMapping("/{id}")
    public GinasioResponse editarGinasio(@PathVariable Long id, @RequestBody @Valid  GinasioRequest request){
            return ginasioService.editarGinasio(id, request);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarGinasio( @PathVariable Long id) {
        ginasioService.deletarGinasio(id);
    }

}
