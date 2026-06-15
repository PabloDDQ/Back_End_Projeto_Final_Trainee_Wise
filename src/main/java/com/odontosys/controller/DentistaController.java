package com.odontosys.controller;

import com.odontosys.dto.request.DentistaRequestDTO;
import com.odontosys.dto.response.DentistaResponseDTO;
import com.odontosys.service.DentistaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dentistas")
public class DentistaController {

    private final DentistaService dentistaService;

    public DentistaController(DentistaService dentistaService) {
        this.dentistaService = dentistaService;
    }

    @GetMapping
    public ResponseEntity<List<DentistaResponseDTO>> listarTodos() {
        return ResponseEntity.ok(dentistaService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DentistaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(dentistaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<DentistaResponseDTO> criar(@Valid @RequestBody DentistaRequestDTO dto) {
        return ResponseEntity.status(201).body(dentistaService.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DentistaResponseDTO> atualizar(@PathVariable Long id,
            @Valid @RequestBody DentistaRequestDTO dto) {
        return ResponseEntity.ok(dentistaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        dentistaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
