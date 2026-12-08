package br.com.medpro.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import org.junit.jupiter.api.Test;

import br.com.medpro.enums.MotivoCancelamento;
import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.model.entity.Consulta;
import br.com.medpro.repository.ConsultaRepository;
import br.com.medpro.repository.MedicoRepository;
import br.com.medpro.repository.PacienteRepository;
import br.com.medpro.service.validacoes.agendamento.ValidadorHorarioAntecedencia;
import br.com.medpro.service.validacoes.agendamento.ValidadorHorarioFuncionamentoClinica;
import br.com.medpro.service.validacoes.agendamento.ValidadorMedicoAtivo;
import br.com.medpro.service.validacoes.agendamento.ValidadorMedicoComOutraConsultaNoMesmoHorario;
import br.com.medpro.service.validacoes.agendamento.ValidadorPacienteAtivo;
import br.com.medpro.service.validacoes.agendamento.ValidadorPacienteSemOutraConsultaNoDia;
import br.com.medpro.service.validacoes.cancelamento.ValidadorAntecedenciaCancelamento;
import br.com.medpro.service.validacoes.cancelamento.ValidadorConsultaJaCancelada;

class ValidadoresConsultaTest {

    private static LocalDateTime proxima(DayOfWeek dia, int hora, int minuto) {
        return LocalDateTime.now().plusDays(7).with(TemporalAdjusters.next(dia))
                .withHour(hora).withMinute(minuto).withSecond(0).withNano(0);
    }

    private static DadosAgendamentoConsulta dados(Long idMedico, LocalDateTime data) {
        return new DadosAgendamentoConsulta(idMedico, 1L, data);
    }

    @Test
    void horarioFuncionamento() {
        var v = new ValidadorHorarioFuncionamentoClinica();
        assertDoesNotThrow(() -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 7, 0))));
        assertDoesNotThrow(() -> v.validar(dados(1L, proxima(DayOfWeek.SATURDAY, 18, 0))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.SUNDAY, 10, 0))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 6, 59))));
        // termina às 19:30, depois do fechamento
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 18, 30))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 19, 0))));
    }

    @Test
    void antecedenciaMinimaDe30Minutos() {
        var v = new ValidadorHorarioAntecedencia();
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, LocalDateTime.now().plusMinutes(29))));
        assertDoesNotThrow(() -> v.validar(dados(1L, LocalDateTime.now().plusMinutes(31))));
    }

    @Test
    void pacienteEMedicoAtivos() {
        var pacientes = mock(PacienteRepository.class);
        var medicos = mock(MedicoRepository.class);
        when(pacientes.findAtivoById(1L)).thenReturn(false);
        when(medicos.findAtivoById(2L)).thenReturn(false);
        when(medicos.findAtivoById(3L)).thenReturn(true);
        var data = proxima(DayOfWeek.MONDAY, 10, 0);

        assertThrows(ValidacaoException.class, () -> new ValidadorPacienteAtivo(pacientes).validar(dados(2L, data)));
        var vm = new ValidadorMedicoAtivo(medicos);
        assertThrows(ValidacaoException.class, () -> vm.validar(dados(2L, data)));
        assertDoesNotThrow(() -> vm.validar(dados(3L, data)));
        assertDoesNotThrow(() -> vm.validar(dados(null, data)));
    }

    @Test
    void pacienteSemOutraConsultaNoDiaEMedicoLivre() {
        var consultas = mock(ConsultaRepository.class);
        var data = proxima(DayOfWeek.MONDAY, 10, 0);
        when(consultas.existsByPacienteIdAndMotivoCancelamentoIsNullAndDataBetween(eq(1L), any(), any()))
                .thenReturn(true);
        when(consultas.existsByMedicoIdAndMotivoCancelamentoIsNullAndDataGreaterThanAndDataLessThan(
                2L, data.minusHours(1), data.plusHours(1))).thenReturn(true);

        assertThrows(ValidacaoException.class,
                () -> new ValidadorPacienteSemOutraConsultaNoDia(consultas).validar(dados(2L, data)));
        var vm = new ValidadorMedicoComOutraConsultaNoMesmoHorario(consultas);
        assertThrows(ValidacaoException.class, () -> vm.validar(dados(2L, data)));
        assertDoesNotThrow(() -> vm.validar(dados(3L, data)));
    }

    @Test
    void cancelamento() {
        var antecedencia = new ValidadorAntecedenciaCancelamento();
        var jaCancelada = new ValidadorConsultaJaCancelada();
        var amanhaMenos = new Consulta(null, null, LocalDateTime.now().plusHours(23));
        var depois = new Consulta(null, null, LocalDateTime.now().plusHours(25));

        assertThrows(ValidacaoException.class, () -> antecedencia.validar(amanhaMenos));
        assertDoesNotThrow(() -> antecedencia.validar(depois));
        assertDoesNotThrow(() -> jaCancelada.validar(depois));
        depois.cancelar(MotivoCancelamento.OUTROS);
        assertThrows(ValidacaoException.class, () -> jaCancelada.validar(depois));
    }
}
