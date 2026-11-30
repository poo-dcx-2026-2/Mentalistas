package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.AcervoService;
import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.EmprestimoService;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioService;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.ExemplarIndisponivelException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.LimiteDeEmprestimosExcedidoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.UsuarioInativoException;
import br.ufpb.dcx.poo.biblioteca.inicial.RelatoriosNaoImplementados;
import br.ufpb.dcx.poo.biblioteca.persistencia.DiretorioDeDados;

import java.time.LocalDate;

/**
 * Facade do sistema: reúne os serviços e delega. Não faz E/S; a persistência
 * é do RepositorioEmArquivos (conversão) e do ArquivoDeTabela (arquivos).
 */
public class Locadora implements Biblioteca {

    private AcervoDeJogos acervo = new AcervoDeJogos();
    private DadosdoUsuario usuarios = new DadosdoUsuario();
    private final RelatoriosNaoImplementados relatorios =
            new RelatoriosNaoImplementados();
    private EmprestimosDeJogos emprestimo =
            new EmprestimosDeJogos(acervo, usuarios);

    @Override
    public AcervoService acervo() { return acervo; }

    @Override
    public UsuarioService usuarios() { return usuarios; }

    @Override
    public EmprestimoService emprestimos() { return emprestimo; }

    @Override
    public RelatorioService relatorios() { return relatorios; }

    @Override
    public void salvar() throws PersistenciaException {
        new RepositorioEmArquivos(DiretorioDeDados.atual())
                .salvar(acervo, usuarios, emprestimo);
    }

    /**
     * Carrega ao lado e troca no fim: se qualquer arquivo estiver corrompido,
     * o estado em memória continua o de antes. Pasta ou arquivos ausentes
     * resultam em estado vazio.
     */
    @Override
    public void carregar() throws PersistenciaException {
        AcervoDeJogos novoAcervo = new AcervoDeJogos();
        DadosdoUsuario novosUsuarios = new DadosdoUsuario();
        EmprestimosDeJogos novosEmprestimos =
                new EmprestimosDeJogos(novoAcervo, novosUsuarios);

        new RepositorioEmArquivos(DiretorioDeDados.atual())
                .carregar(novoAcervo, novosUsuarios, novosEmprestimos);

        this.acervo = novoAcervo;
        this.usuarios = novosUsuarios;
        this.emprestimo = novosEmprestimos;
    }

    // ------------------------------------------------------------------
    // Extensão autoral (será movida para um serviço próprio em outro PR)
    // ------------------------------------------------------------------

    public String emprestarComVerificacaoDeIdade(
            String tombo, String matricula, LocalDate data)
            throws RecursoNaoEncontradoException,
            ExemplarIndisponivelException,
            UsuarioInativoException,
            LimiteDeEmprestimosExcedidoException {

        if (tombo == null || tombo.isBlank()
                || matricula == null || matricula.isBlank()
                || data == null) {
            return emprestimo.emprestar(tombo, matricula, data);
        }

        Usuario usuario = usuarios.localizar(matricula);

        Exemplar exemplar = null;

        for (Jogo jogo : acervo.itens()) {
            for (Exemplar e : jogo.getExemplares()) {
                if (e.getTombo().equals(tombo)) {
                    exemplar = e;
                    break;
                }
            }

            if (exemplar != null) {
                break;
            }
        }

        if (exemplar == null) {
            return emprestimo.emprestar(tombo, matricula, data);
        }

        if (usuario.getIdade()
                < exemplar.getItem().getClassificacaoIndicativa()) {
            throw new IllegalArgumentException(
                    "Idade insuficiente para alugar este jogo.");
        }

        return emprestimo.emprestar(tombo, matricula, data);
    }
}
