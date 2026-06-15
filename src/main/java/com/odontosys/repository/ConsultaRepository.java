package com.odontosys.repository;

import com.odontosys.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    List<Consulta> findByDentistaId(Long dentistaId);

    @Query("SELECT c FROM Consulta c WHERE c.dentista.id = :dentistaId "
            + "AND c.status = 'AGENDADA' "
            + "AND ((c.dataInicio < :dataFim) AND (c.dataFim > :dataInicio))")
    List<Consulta> findConflitosHorario(
            @Param("dentistaId") Long dentistaId,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim
    );

    @Query("SELECT c FROM Consulta c WHERE c.dentista.id = :dentistaId "
            + "AND c.status = 'AGENDADA' "
            + "AND c.id <> :consultaId "
            + "AND ((c.dataInicio < :dataFim) AND (c.dataFim > :dataInicio))")
    List<Consulta> findConflitosHorarioExcluindo(
            @Param("dentistaId") Long dentistaId,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim,
            @Param("consultaId") Long consultaId
    );
}
