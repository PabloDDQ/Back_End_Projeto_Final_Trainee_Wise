package com.odontosys.controller;

import com.odontosys.dto.request.LoginRequestDTO;
import com.odontosys.dto.request.UsuarioRequestDTO;
import com.odontosys.dto.response.TokenResponseDTO;
import com.odontosys.dto.response.UsuarioResponseDTO;
import com.odontosys.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(201).body(authService.registrar(dto));
    }
}
