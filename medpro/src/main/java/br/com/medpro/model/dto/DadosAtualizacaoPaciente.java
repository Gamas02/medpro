package br.com.medpro.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DadosAtualizacaoPaciente(
    @NotNull Long id,
    String nome,
    @Pattern(regexp = "\\d{10,11}") String telefone,
    @Valid DadosEndereco endereco) {
}
