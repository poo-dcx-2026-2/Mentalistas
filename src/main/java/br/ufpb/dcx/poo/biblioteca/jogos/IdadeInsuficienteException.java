package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.OperacaoNaoPermitidaException;

/** O usuário não tem a idade mínima da classificação indicativa do jogo. */
public class IdadeInsuficienteException extends OperacaoNaoPermitidaException {

    private static final long serialVersionUID = 1L;

    public IdadeInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
