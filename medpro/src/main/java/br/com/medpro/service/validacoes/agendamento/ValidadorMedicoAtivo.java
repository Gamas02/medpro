package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.repository.MedicoRepository;

@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamentoDeConsulta {

    private final MedicoRepository repository;

    public ValidadorMedicoAtivo(MedicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        // Sem médico informado, o serviço escolhe apenas entre médicos ativos.
        if (dados.idMedico() == null) {
            return;
        }
        var ativo = repository.findAtivoById(dados.idMedico());
        if (!Boolean.TRUE.equals(ativo)) {
            throw new ValidacaoException("Consulta não pode ser agendada com médico inativo");
        }
    }
}
