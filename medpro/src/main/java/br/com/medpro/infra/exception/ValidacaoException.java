package br.com.medpro.infra.exception;

/** Violação de regra de negócio: tratada como 400 Bad Request pelo TratadorDeErros. */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
