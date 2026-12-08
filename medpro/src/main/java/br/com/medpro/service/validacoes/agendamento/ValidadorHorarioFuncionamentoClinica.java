package br.com.medpro.service.validacoes.agendamento;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.service.ConsultaService;

/** Segunda a sábado, das 07:00 às 19:00. Como a consulta dura 1h, o último início possível é 18:00. */
@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(19, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var inicio = dados.data();
        var fim = inicio.plus(ConsultaService.DURACAO_CONSULTA);

        var domingo = inicio.getDayOfWeek() == DayOfWeek.SUNDAY;
        var antesDaAbertura = inicio.toLocalTime().isBefore(ABERTURA);
        var depoisDoFechamento = !fim.toLocalDate().equals(inicio.toLocalDate())
                || fim.toLocalTime().isAfter(FECHAMENTO);

        if (domingo || antesDaAbertura || depoisDoFechamento) {
            throw new ValidacaoException("Consulta fora do horário de funcionamento da clínica "
                    + "(segunda a sábado, das 07:00 às 19:00)");
        }
    }
}
