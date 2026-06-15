package com.odontosys.service;

import com.odontosys.dto.request.ConsultaRequestDTO;
import com.odontosys.dto.response.ConsultaResponseDTO;
import com.odontosys.enums.StatusConsulta;
import com.odontosys.exception.BusinessException;
import com.odontosys.exception.ResourceNotFoundException;
import com.odontosys.model.Consulta;
import com.odontosys.model.Dentista;
import com.odontosys.model.Paciente;
import com.odontosys.model.Usuario;
import com.odontosys.repository.ConsultaRepository;
import com.odontosys.repository.DentistaRepository;
import com.odontosys.repository.PacienteRepository;
import com.odontosys.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final DentistaRepository dentistaRepository;
    private final UsuarioRepository usuarioRepository;

    public ConsultaService(ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            DentistaRepository dentistaRepository,
            UsuarioRepository usuarioRepository) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.dentistaRepository = dentistaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<ConsultaResponseDTO> listarTodas() {
        return consultaRepository.findAll()
                .stream()
                .map(ConsultaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ConsultaResponseDTO> listarPorDentista(Long dentistaId) {
        return consultaRepository.findByDentistaId(dentistaId)
                .stream()
                .map(ConsultaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public ConsultaResponseDTO buscarPorId(Long id) {
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta não encontrada com id: " + id));
        return ConsultaResponseDTO.fromEntity(consulta);
    }

    public ConsultaResponseDTO agendar(ConsultaRequestDTO dto) {
        validarDatas(dto.getDataInicio(), dto.getDataFim());
        validarDataFutura(dto.getDataInicio());

        List<Consulta> conflitos = consultaRepository.findConflitosHorario(
                dto.getDentistaId(), dto.getDataInicio(), dto.getDataFim());
        if (!conflitos.isEmpty()) {
            throw new BusinessException("Dentista já possui consulta agendada nesse horário");
        }

        Paciente paciente = pacienteRepository.findById(dto.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado com id: " + dto.getPacienteId()));
        Dentista dentista = dentistaRepository.findById(dto.getDentistaId())
                .orElseThrow(() -> new ResourceNotFoundException("Dentista não encontrado com id: " + dto.getDentistaId()));
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + dto.getUsuarioId()));

        if (!dentista.getAtivo()) {
            throw new BusinessException("Dentista está inativo e não pode receber agendamentos");
        }

        Consulta consulta = new Consulta();
        consulta.setDescricao(dto.getDescricao());
        consulta.setDataInicio(dto.getDataInicio());
        consulta.setDataFim(dto.getDataFim());
        consulta.setDataRegistro(LocalDateTime.now());
        consulta.setStatus(StatusConsulta.AGENDADA);
        consulta.setPaciente(paciente);
        consulta.setDentista(dentista);
        consulta.setUsuario(usuario);

        return ConsultaResponseDTO.fromEntity(consultaRepository.save(consulta));
    }

    public ConsultaResponseDTO atualizar(Long id, ConsultaRequestDTO dto) {
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta não encontrada com id: " + id));

        if (consulta.getStatus() == StatusConsulta.CANCELADA) {
            throw new BusinessException("Não é possível atualizar uma consulta cancelada");
        }
        if (consulta.getStatus() == StatusConsulta.FINALIZADA) {
            throw new BusinessException("Não é possível atualizar uma consulta finalizada");
        }

        validarDatas(dto.getDataInicio(), dto.getDataFim());
        validarDataFutura(dto.getDataInicio());

        List<Consulta> conflitos = consultaRepository.findConflitosHorarioExcluindo(
                dto.getDentistaId(), dto.getDataInicio(), dto.getDataFim(), id);
        if (!conflitos.isEmpty()) {
            throw new BusinessException("Dentista já possui consulta agendada nesse horário");
        }

        Paciente paciente = pacienteRepository.findById(dto.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado com id: " + dto.getPacienteId()));
        Dentista dentista = dentistaRepository.findById(dto.getDentistaId())
                .orElseThrow(() -> new ResourceNotFoundException("Dentista não encontrado com id: " + dto.getDentistaId()));
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + dto.getUsuarioId()));

        consulta.setDescricao(dto.getDescricao());
        consulta.setDataInicio(dto.getDataInicio());
        consulta.setDataFim(dto.getDataFim());
        consulta.setPaciente(paciente);
        consulta.setDentista(dentista);
        consulta.setUsuario(usuario);

        return ConsultaResponseDTO.fromEntity(consultaRepository.save(consulta));
    }

    public void deletar(Long id) {
        if (!consultaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Consulta não encontrada com id: " + id);
        }
        consultaRepository.deleteById(id);
    }

    public ConsultaResponseDTO cancelar(Long id, Map<String, String> body) {
        String motivo = body.get("motivoCancelamento");
        if (motivo == null || motivo.isBlank()) {
            throw new BusinessException("Motivo de cancelamento é obrigatório");
        }

        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta não encontrada com id: " + id));

        if (consulta.getStatus() == StatusConsulta.CANCELADA) {
            throw new BusinessException("Consulta já está cancelada");
        }
        if (consulta.getStatus() == StatusConsulta.FINALIZADA) {
            throw new BusinessException("Não é possível cancelar uma consulta finalizada");
        }

        consulta.setStatus(StatusConsulta.CANCELADA);
        consulta.setMotivoCancelamento(motivo);

        return ConsultaResponseDTO.fromEntity(consultaRepository.save(consulta));
    }

    private void validarDatas(LocalDateTime dataInicio, LocalDateTime dataFim) {
        if (!dataFim.isAfter(dataInicio)) {
            throw new BusinessException("A data de fim deve ser posterior à data de início");
        }
    }

    private void validarDataFutura(LocalDateTime dataInicio) {
        if (!dataInicio.isAfter(LocalDateTime.now())) {
            throw new BusinessException("Não é permitido agendar consultas em datas passadas");
        }
    }
}
