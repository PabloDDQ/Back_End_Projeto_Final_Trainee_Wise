package com.odontosys.repository;

import com.odontosys.model.Dentista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DentistaRepository extends JpaRepository<Dentista, Long> {

    Optional<Dentista> findByEmail(String email);

    Optional<Dentista> findByCpf(String cpf);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    boolean existsByCro(String cro);

    @Query("SELECT d FROM Dentista d LEFT JOIN FETCH d.especialidades WHERE d.id = :id")
    Optional<Dentista> findByIdWithEspecialidades(@Param("id") Long id);
}
