package br.com.medpro.service.validacoes.agendamento;

import br.com.medpro.model.dto.DadosAgendamentoConsulta;

public interface ValidadorAgendamentoDeConsulta {

    /** Lança ValidacaoException quando a regra é violada. */
    void validar(DadosAgendamentoConsulta dados);
}
