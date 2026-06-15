package com.odontosys.service;

import com.odontosys.dto.request.EspecialidadeRequestDTO;
import com.odontosys.dto.response.EspecialidadeResponseDTO;
import com.odontosys.exception.BusinessException;
import com.odontosys.exception.ResourceNotFoundException;
import com.odontosys.model.Especialidade;
import com.odontosys.repository.EspecialidadeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EspecialidadeService {

    private final EspecialidadeRepository especialidadeRepository;

    public EspecialidadeService(EspecialidadeRepository especialidadeRepository) {
        this.especialidadeRepository = especialidadeRepository;
    }

    public List<EspecialidadeResponseDTO> listarTodas() {
        return especialidadeRepository.findAll()
                .stream()
                .map(EspecialidadeResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public EspecialidadeResponseDTO buscarPorId(Long id) {
        Especialidade esp = especialidadeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Especialidade não encontrada com id: " + id));
        return EspecialidadeResponseDTO.fromEntity(esp);
    }

    public EspecialidadeResponseDTO criar(EspecialidadeRequestDTO dto) {
        if (especialidadeRepository.existsByNome(dto.getNome())) {
            throw new BusinessException("Especialidade com esse nome já existe");
        }

        Especialidade esp = new Especialidade();
        esp.setNome(dto.getNome());

        return EspecialidadeResponseDTO.fromEntity(especialidadeRepository.save(esp));
    }

    public EspecialidadeResponseDTO atualizar(Long id, EspecialidadeRequestDTO dto) {
        Especialidade esp = especialidadeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Especialidade não encontrada com id: " + id));

        if (!esp.getNome().equals(dto.getNome()) && especialidadeRepository.existsByNome(dto.getNome())) {
            throw new BusinessException("Já existe uma especialidade com esse nome");
        }

        esp.setNome(dto.getNome());
        return EspecialidadeResponseDTO.fromEntity(especialidadeRepository.save(esp));
    }

    public void deletar(Long id) {
        if (!especialidadeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Especialidade não encontrada com id: " + id);
        }
        especialidadeRepository.deleteById(id);
    }
}
