package br.ufpb.dcx.poo.biblioteca.persistencia;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;

/** Cria PersistenciaException preservando a causa original. */
public final class ErrosDePersistencia {

    private ErrosDePersistencia() { }

    /**
     * O contrato só tem o construtor com mensagem em PersistenciaException:
     * a causa (IOException, NumberFormatException...) entra por initCause.
     */
    public static PersistenciaException falha(String mensagem, Throwable causa) {
        PersistenciaException excecao = new PersistenciaException(mensagem);
        excecao.initCause(causa);
        return excecao;
    }
}
