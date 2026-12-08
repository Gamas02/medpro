package br.com.medpro.service.validacoes.agendamento;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;

@Component
public class ValidadorHorarioAntecedencia implements ValidadorAgendamentoDeConsulta {

    private static final Duration ANTECEDENCIA_MINIMA = Duration.ofMinutes(30);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var agora = LocalDateTime.now();
        if (Duration.between(agora, dados.data()).compareTo(ANTECEDENCIA_MINIMA) < 0) {
            throw new ValidacaoException("A consulta deve ser agendada com antecedência mínima de 30 minutos");
        }
    }
}
