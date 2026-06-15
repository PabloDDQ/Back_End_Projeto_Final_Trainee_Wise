package com.odontosys.service;

import com.odontosys.dto.request.DentistaRequestDTO;
import com.odontosys.dto.response.DentistaResponseDTO;
import com.odontosys.exception.BusinessException;
import com.odontosys.exception.ResourceNotFoundException;
import com.odontosys.model.Dentista;
import com.odontosys.model.Especialidade;
import com.odontosys.repository.DentistaRepository;
import com.odontosys.repository.EspecialidadeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DentistaService {

    private final DentistaRepository dentistaRepository;
    private final EspecialidadeRepository especialidadeRepository;

    public DentistaService(DentistaRepository dentistaRepository, EspecialidadeRepository especialidadeRepository) {
        this.dentistaRepository = dentistaRepository;
        this.especialidadeRepository = especialidadeRepository;
    }

    public List<DentistaResponseDTO> listarTodos() {
        return dentistaRepository.findAll()
                .stream()
                .map(d -> {
                    Dentista dentista = dentistaRepository.findByIdWithEspecialidades(d.getId()).orElse(d);
                    return DentistaResponseDTO.fromEntity(dentista);
                })
                .collect(Collectors.toList());
    }

    public DentistaResponseDTO buscarPorId(Long id) {
        Dentista dentista = dentistaRepository.findByIdWithEspecialidades(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dentista não encontrado com id: " + id));
        return DentistaResponseDTO.fromEntity(dentista);
    }

    public DentistaResponseDTO criar(DentistaRequestDTO dto) {
        if (dentistaRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email já cadastrado para outro dentista");
        }
        if (dentistaRepository.existsByCpf(dto.getCpf())) {
            throw new BusinessException("CPF já cadastrado para outro dentista");
        }
        if (dentistaRepository.existsByCro(dto.getCro())) {
            throw new BusinessException("CRO já cadastrado para outro dentista");
        }

        Dentista dentista = new Dentista();
        dentista.setNome(dto.getNome());
        dentista.setCpf(dto.getCpf());
        dentista.setEmail(dto.getEmail());
        dentista.setCro(dto.getCro());
        dentista.setDataCriacao(LocalDateTime.now());
        dentista.setAtivo(true);
        dentista.setEspecialidades(resolverEspecialidades(dto.getEspecialidadeIds()));

        return DentistaResponseDTO.fromEntity(dentistaRepository.save(dentista));
    }

    public DentistaResponseDTO atualizar(Long id, DentistaRequestDTO dto) {
        Dentista dentista = dentistaRepository.findByIdWithEspecialidades(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dentista não encontrado com id: " + id));

        if (!dentista.getEmail().equals(dto.getEmail()) && dentistaRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email já está em uso por outro dentista");
        }
        if (!dentista.getCpf().equals(dto.getCpf()) && dentistaRepository.existsByCpf(dto.getCpf())) {
            throw new BusinessException("CPF já está em uso por outro dentista");
        }
        if (!dentista.getCro().equals(dto.getCro()) && dentistaRepository.existsByCro(dto.getCro())) {
            throw new BusinessException("CRO já está em uso por outro dentista");
        }

        dentista.setNome(dto.getNome());
        dentista.setCpf(dto.getCpf());
        dentista.setEmail(dto.getEmail());
        dentista.setCro(dto.getCro());
        dentista.setEspecialidades(resolverEspecialidades(dto.getEspecialidadeIds()));

        return DentistaResponseDTO.fromEntity(dentistaRepository.save(dentista));
    }

    public void deletar(Long id) {
        if (!dentistaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Dentista não encontrado com id: " + id);
        }
        dentistaRepository.deleteById(id);
    }

    private List<Especialidade> resolverEspecialidades(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        return ids.stream()
                .map(espId -> especialidadeRepository.findById(espId)
                .orElseThrow(() -> new ResourceNotFoundException("Especialidade não encontrada com id: " + espId)))
                .collect(Collectors.toList());
    }
}
