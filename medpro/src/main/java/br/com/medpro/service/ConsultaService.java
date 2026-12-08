package br.com.medpro.service;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.model.dto.DadosCancelamentoConsulta;
import br.com.medpro.model.dto.DadosDetalhamentoConsulta;
import br.com.medpro.model.entity.Consulta;
import br.com.medpro.model.entity.Medico;
import br.com.medpro.repository.ConsultaRepository;
import br.com.medpro.repository.MedicoRepository;
import br.com.medpro.repository.PacienteRepository;
import br.com.medpro.service.validacoes.agendamento.ValidadorAgendamentoDeConsulta;
import br.com.medpro.service.validacoes.cancelamento.ValidadorCancelamentoDeConsulta;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ConsultaService {

    /** Toda consulta tem duração fixa de 1 hora. */
    public static final Duration DURACAO_CONSULTA = Duration.ofHours(1);

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final List<ValidadorAgendamentoDeConsulta> validadoresAgendamento;
    private final List<ValidadorCancelamentoDeConsulta> validadoresCancelamento;

    public ConsultaService(ConsultaRepository consultaRepository, MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository, List<ValidadorAgendamentoDeConsulta> validadoresAgendamento,
            List<ValidadorCancelamentoDeConsulta> validadoresCancelamento) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.validadoresAgendamento = validadoresAgendamento;
        this.validadoresCancelamento = validadoresCancelamento;
    }

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        // ids inexistentes -> 404, antes das regras de negócio (400)
        var paciente = pacienteRepository.findById(dados.idPaciente())
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));
        if (dados.idMedico() != null && !medicoRepository.existsById(dados.idMedico())) {
            throw new EntityNotFoundException("Médico não encontrado");
        }

        validadoresAgendamento.forEach(v -> v.validar(dados));

        var medico = escolherMedico(dados);
        var consulta = consultaRepository.save(new Consulta(medico, paciente, dados.data()));
        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(dados.idConsulta())
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada"));

        validadoresCancelamento.forEach(v -> v.validar(consulta));

        consulta.cancelar(dados.motivo());
    }

    @Transactional(readOnly = true)
    public Page<DadosDetalhamentoConsulta> listar(Pageable paginacao) {
        return consultaRepository.findAll(paginacao).map(DadosDetalhamentoConsulta::new);
    }

    @Transactional(readOnly = true)
    public DadosDetalhamentoConsulta detalhar(Long id) {
        return consultaRepository.findById(id)
                .map(DadosDetalhamentoConsulta::new)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada"));
    }

    private Medico escolherMedico(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() != null) {
            return medicoRepository.getReferenceById(dados.idMedico());
        }
        var livres = medicoRepository.findMedicosLivres(
                dados.data().minus(DURACAO_CONSULTA), dados.data().plus(DURACAO_CONSULTA));
        if (livres.isEmpty()) {
            throw new ValidacaoException("Nenhum médico disponível nessa data/hora");
        }
        return livres.get(ThreadLocalRandom.current().nextInt(livres.size()));
    }
}
