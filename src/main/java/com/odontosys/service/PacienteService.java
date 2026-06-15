package com.odontosys.service;

import com.odontosys.dto.request.PacienteRequestDTO;
import com.odontosys.dto.response.PacienteResponseDTO;
import com.odontosys.exception.BusinessException;
import com.odontosys.exception.ResourceNotFoundException;
import com.odontosys.model.Paciente;
import com.odontosys.repository.PacienteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public List<PacienteResponseDTO> listarTodos() {
        return pacienteRepository.findAll()
                .stream()
                .map(PacienteResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public PacienteResponseDTO buscarPorId(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado com id: " + id));
        return PacienteResponseDTO.fromEntity(paciente);
    }

    public PacienteResponseDTO criar(PacienteRequestDTO dto) {
        if (pacienteRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email já cadastrado para outro paciente");
        }
        if (pacienteRepository.existsByCpf(dto.getCpf())) {
            throw new BusinessException("CPF já cadastrado para outro paciente");
        }

        Paciente paciente = new Paciente();
        paciente.setNome(dto.getNome());
        paciente.setCpf(dto.getCpf());
        paciente.setEmail(dto.getEmail());
        paciente.setTelefone(dto.getTelefone());
        paciente.setDataCriacao(LocalDateTime.now());

        return PacienteResponseDTO.fromEntity(pacienteRepository.save(paciente));
    }

    public PacienteResponseDTO atualizar(Long id, PacienteRequestDTO dto) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado com id: " + id));

        if (!paciente.getEmail().equals(dto.getEmail()) && pacienteRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email já está em uso por outro paciente");
        }
        if (!paciente.getCpf().equals(dto.getCpf()) && pacienteRepository.existsByCpf(dto.getCpf())) {
            throw new BusinessException("CPF já está em uso por outro paciente");
        }

        paciente.setNome(dto.getNome());
        paciente.setCpf(dto.getCpf());
        paciente.setEmail(dto.getEmail());
        paciente.setTelefone(dto.getTelefone());

        return PacienteResponseDTO.fromEntity(pacienteRepository.save(paciente));
    }

    public void deletar(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paciente não encontrado com id: " + id);
        }
        pacienteRepository.deleteById(id);
    }
}
