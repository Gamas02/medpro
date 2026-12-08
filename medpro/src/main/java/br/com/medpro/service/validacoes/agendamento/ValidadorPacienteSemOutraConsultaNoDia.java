package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.repository.ConsultaRepository;

@Component
public class ValidadorPacienteSemOutraConsultaNoDia implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorPacienteSemOutraConsultaNoDia(ConsultaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var dia = dados.data().toLocalDate();
        var possuiOutraConsulta = repository.existsByPacienteIdAndMotivoCancelamentoIsNullAndDataBetween(
                dados.idPaciente(), dia.atStartOfDay(), dia.atTime(23, 59, 59));
        if (possuiOutraConsulta) {
            throw new ValidacaoException("Paciente já possui uma consulta agendada nesse dia");
        }
    }
}
