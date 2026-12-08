package br.com.medpro.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.medpro.model.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    @Override
    @EntityGraph(attributePaths = { "medico", "paciente" })
    Page<Consulta> findAll(Pageable paginacao);

    boolean existsByPacienteIdAndMotivoCancelamentoIsNullAndDataBetween(Long idPaciente,
            LocalDateTime inicio, LocalDateTime fim);

    /** Consultas não canceladas do médico que se sobrepõem a uma consulta de 1h iniciando em data. */
    boolean existsByMedicoIdAndMotivoCancelamentoIsNullAndDataGreaterThanAndDataLessThan(Long idMedico,
            LocalDateTime limiteInferior, LocalDateTime limiteSuperior);
}
