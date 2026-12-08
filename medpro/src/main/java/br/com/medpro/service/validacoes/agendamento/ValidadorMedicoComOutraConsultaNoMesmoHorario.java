package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.repository.ConsultaRepository;
import br.com.medpro.service.ConsultaService;

/** Como toda consulta dura 1h, também barra horários que se sobrepõem (ex.: 10:00 e 10:30). */
@Component
public class ValidadorMedicoComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorMedicoComOutraConsultaNoMesmoHorario(ConsultaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }
        var ocupado = repository.existsByMedicoIdAndMotivoCancelamentoIsNullAndDataGreaterThanAndDataLessThan(
                dados.idMedico(),
                dados.data().minus(ConsultaService.DURACAO_CONSULTA),
                dados.data().plus(ConsultaService.DURACAO_CONSULTA));
        if (ocupado) {
            throw new ValidacaoException("Médico já possui outra consulta agendada nesse horário");
        }
    }
}
