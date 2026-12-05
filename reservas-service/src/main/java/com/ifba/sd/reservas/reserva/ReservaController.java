package com.ifba.sd.reservas.reserva;

import com.ifba.sd.reservas.reserva.dto.ReservaRequest;
import com.ifba.sd.reservas.reserva.dto.ReservaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/reserva")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping("/sala/{salaId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse registrar(@Valid @RequestBody ReservaRequest request,
                                     @PathVariable UUID salaId,
                                     @RequestHeader(value = "X-Usuario-Id", required = false) UUID criadorId) {
        return reservaService.registrar(request, salaId, criadorId);
    }

    @GetMapping
    public List<ReservaResponse> listar() {
        return reservaService.listar();
    }

    @GetMapping("/sala/{salaId}")
    public List<ReservaResponse> listarPorSala(@PathVariable UUID salaId) {
        return reservaService.listarPorSala(salaId);
    }

    @DeleteMapping("/{reservaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable UUID reservaId) {
        reservaService.cancelar(reservaId);
    }

    @PatchMapping("/{reservaId}/check-in")
    @ResponseStatus(HttpStatus.OK)
    public void checkIn(@PathVariable UUID reservaId) {
        reservaService.checkIn(reservaId);
    }

    @PatchMapping("/{reservaId}/check-out")
    @ResponseStatus(HttpStatus.OK)
    public void checkOut(@PathVariable UUID reservaId) {
        reservaService.checkOut(reservaId);
    }
}
