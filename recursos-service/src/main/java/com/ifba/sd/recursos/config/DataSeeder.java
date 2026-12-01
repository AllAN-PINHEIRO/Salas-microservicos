package com.ifba.sd.recursos.config;

import com.ifba.sd.recursos.sala.Sala;
import com.ifba.sd.recursos.sala.SalaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final SalaRepository salaRepository;

    @Override
    public void run(String... args) {
        if (salaRepository.count() > 0) {
            return;
        }
        log.info("Populando salas de exemplo");
        salaRepository.saveAll(List.of(
                Sala.builder().nome("Laboratorio 1").capacidade(30).localizacao("Bloco A").ativo(true).build(),
                Sala.builder().nome("Sala de reuniao").capacidade(8).localizacao("Bloco B").ativo(true).build(),
                Sala.builder().nome("Auditorio").capacidade(120).localizacao("Bloco C").ativo(true).build()
        ));
    }
}
