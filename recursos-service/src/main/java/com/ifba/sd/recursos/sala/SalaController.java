package com.ifba.sd.recursos.sala;

import com.ifba.sd.recursos.sala.dto.SalaRequest;
import com.ifba.sd.recursos.sala.dto.SalaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/salas")
@RequiredArgsConstructor
public class SalaController {

    private final SalaService salaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaResponse criar(@Valid @RequestBody SalaRequest request) {
        return salaService.criar(request);
    }

    @GetMapping
    public List<SalaResponse> listar() {
        return salaService.listar();
    }

    @GetMapping("/{salaId}")
    public SalaResponse buscar(@PathVariable UUID salaId) {
        return salaService.buscar(salaId);
    }

    @DeleteMapping("/{salaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable UUID salaId) {
        salaService.deletar(salaId);
    }
}
