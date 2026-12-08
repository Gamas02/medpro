package br.com.medpro.service.validacoes.cancelamento;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.entity.Consulta;

@Component
public class ValidadorAntecedenciaCancelamento implements ValidadorCancelamentoDeConsulta {

    private static final Duration ANTECEDENCIA_MINIMA = Duration.ofHours(24);

    @Override
    public void validar(Consulta consulta) {
        if (Duration.between(LocalDateTime.now(), consulta.getData()).compareTo(ANTECEDENCIA_MINIMA) < 0) {
            throw new ValidacaoException("A consulta só pode ser cancelada com antecedência mínima de 24 horas");
        }
    }
}
