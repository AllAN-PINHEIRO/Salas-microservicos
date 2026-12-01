package com.ifba.sd.recursos.sala;

import com.ifba.sd.recursos.config.RecursoNaoEncontradoException;
import com.ifba.sd.recursos.sala.dto.SalaRequest;
import com.ifba.sd.recursos.sala.dto.SalaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaResponse criar(SalaRequest request) {
        log.info("Criando sala: {}", request.nome());
        Sala sala = Sala.builder()
                .nome(request.nome())
                .capacidade(request.capacidade())
                .localizacao(request.localizacao())
                .ativo(true)
                .build();
        salaRepository.save(sala);
        return toResponse(sala);
    }

    public List<SalaResponse> listar() {
        return salaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public SalaResponse buscar(UUID salaId) {
        Sala sala = salaRepository.findById(salaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala nao encontrada com id: " + salaId));
        return toResponse(sala);
    }

    public void deletar(UUID salaId) {
        if (!salaRepository.existsById(salaId)) {
            throw new RecursoNaoEncontradoException("Sala nao encontrada com id: " + salaId);
        }
        log.info("Removendo sala: {}", salaId);
        salaRepository.deleteById(salaId);
    }

    private SalaResponse toResponse(Sala sala) {
        return new SalaResponse(
                sala.getId(),
                sala.getNome(),
                sala.getCapacidade(),
                sala.getLocalizacao(),
                sala.isAtivo()
        );
    }
}
