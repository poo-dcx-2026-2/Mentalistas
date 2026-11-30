package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.ExemplarIndisponivelException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.LimiteDeEmprestimosExcedidoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.UsuarioInativoException;

import java.time.LocalDate;

/**
 * Extensão autoral: empréstimo que respeita a classificação indicativa.
 *
 * <p>Fica por fora do contrato: não altera nenhum método de
 * EmprestimoService. Depois de conferir a idade, delega para o próprio
 * emprestar do sistema, que mantém todas as regras e a ordem de exceções
 * do contrato.</p>
 *
 * <p>Ordem de verificação: parâmetros inválidos, tombo ou matrícula
 * inexistente, idade insuficiente e, só então, as regras do contrato
 * (usuário inativo, exemplar indisponível, limite).</p>
 */
public class EmprestimoComClassificacao {

    private final AcervoDeJogos acervo;
    private final DadosdoUsuario usuarios;
    private final EmprestimosDeJogos emprestimos;

    public EmprestimoComClassificacao(AcervoDeJogos acervo,
                                      DadosdoUsuario usuarios,
                                      EmprestimosDeJogos emprestimos) {
        this.acervo = acervo;
        this.usuarios = usuarios;
        this.emprestimos = emprestimos;
    }

    public String emprestar(String tombo, String matricula, LocalDate data)
            throws RecursoNaoEncontradoException,
            ExemplarIndisponivelException,
            UsuarioInativoException,
            LimiteDeEmprestimosExcedidoException,
            IdadeInsuficienteException {

        if (tombo == null || tombo.isBlank()
                || matricula == null || matricula.isBlank()
                || data == null) {
            throw new DadosInvalidosException(
                    "Dados do empréstimo inválidos.");
        }

        Exemplar exemplar = acervo.localizarExemplar(tombo);

        if (exemplar == null) {
            throw new RecursoNaoEncontradoException(
                    "Exemplar não encontrado: " + tombo);
        }

        Usuario usuario = usuarios.localizar(matricula);
        Jogo jogo = exemplar.getItem();

        if (!jogo.admiteIdade(usuario.getIdade())) {
            throw new IdadeInsuficienteException(
                    "Idade insuficiente: o jogo " + jogo.getCodigo()
                            + " é indicado a partir de "
                            + jogo.getClassificacaoIndicativa()
                            + " anos e o usuário tem "
                            + usuario.getIdade() + ".");
        }

        return emprestimos.emprestar(tombo, matricula, data);
    }
}