package com.odontosys.controller;

import com.odontosys.dto.request.ConsultaRequestDTO;
import com.odontosys.dto.response.ConsultaResponseDTO;
import com.odontosys.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    /**
     * Lista consultas. Se dentistaId for informado como query param, filtra
     * pelo dentista. Caso contrário, retorna todas (ADMIN).
     */
    @GetMapping
    public ResponseEntity<List<ConsultaResponseDTO>> listar(
            @RequestParam(required = false) Long dentistaId) {
        if (dentistaId != null) {
            return ResponseEntity.ok(consultaService.listarPorDentista(dentistaId));
        }
        return ResponseEntity.ok(consultaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(consultaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ConsultaResponseDTO> agendar(@Valid @RequestBody ConsultaRequestDTO dto) {
        return ResponseEntity.status(201).body(consultaService.agendar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConsultaResponseDTO> atualizar(@PathVariable Long id,
            @Valid @RequestBody ConsultaRequestDTO dto) {
        return ResponseEntity.ok(consultaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        consultaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ConsultaResponseDTO> cancelar(@PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(consultaService.cancelar(id, body));
    }
}
