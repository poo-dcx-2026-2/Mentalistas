package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.OperacaoNaoPermitidaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.UsuarioInativoException;
import br.ufpb.dcx.poo.biblioteca.jogos.AcervoDeJogos;
import br.ufpb.dcx.poo.biblioteca.jogos.DadosdoUsuario;
import br.ufpb.dcx.poo.biblioteca.jogos.IdadeInsuficienteException;
import br.ufpb.dcx.poo.biblioteca.jogos.Locadora;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Extensão autoral: empréstimo com verificação de classificação indicativa.
 * Cenário: jogo J1 (classificação 16) com o exemplar T-1; usuário U1.
 */
class ClassificacaoIndicativaTest {

    private static final LocalDate DIA = LocalDate.of(2026, 1, 10);

    @TempDir
    Path pasta;

    private Locadora locadora;
    private AcervoDeJogos acervo;
    private DadosdoUsuario usuarios;

    @BeforeEach
    void criarLocadoraComUmJogoDeDezesseisAnos() throws BibliotecaException {
        System.setProperty("biblioteca.dados", pasta.toString());

        locadora = new Locadora();
        acervo = (AcervoDeJogos) locadora.acervo();
        usuarios = (DadosdoUsuario) locadora.usuarios();

        acervo.cadastrarItem("J1", "Jogo de dezesseis", "Autor", "Ação", 2022);
        acervo.adicionarExemplar("J1", "T-1");
        acervo.definirClassificacaoIndicativa("J1", 16);
        usuarios.cadastrarUsuario("U1", "João");
    }

    @AfterEach
    void desfazerAPropriedade() {
        System.clearProperty("biblioteca.dados");
    }

    // ---- fronteira da regra: idade < , = , > classificação ----

    @Test
    @DisplayName("idade 15 para classificação 16: recusa")
    void umAnoAbaixoDaClassificacaoEhRecusado() throws BibliotecaException {
        usuarios.definirIdade("U1", 15);

        assertThrows(IdadeInsuficienteException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    @Test
    @DisplayName("idade 16 para classificação 16: permite")
    void idadeIgualAClassificacaoEhPermitida() throws BibliotecaException {
        usuarios.definirIdade("U1", 16);

        assertDoesNotThrow(
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    @Test
    @DisplayName("idade 17 para classificação 16: permite")
    void umAnoAcimaDaClassificacaoEhPermitido() throws BibliotecaException {
        usuarios.definirIdade("U1", 17);

        assertDoesNotThrow(
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    @Test
    @DisplayName("jogo livre (classificação 0) é permitido a qualquer idade")
    void jogoLivreEhPermitidoAQualquerIdade() throws BibliotecaException {
        acervo.definirClassificacaoIndicativa("J1", 0);
        usuarios.definirIdade("U1", 3);

        assertDoesNotThrow(
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    @Test
    @DisplayName("idade não informada vale 0: só jogos livres")
    void idadeNaoInformadaSoPermiteJogoLivre() {
        assertThrows(IdadeInsuficienteException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    // ---- efeitos ----

    @Test
    @DisplayName("recusa por idade não deixa resíduo: exemplar livre e usuário sem empréstimo")
    void recusaPorIdadeNaoAlteraNada() throws BibliotecaException {
        usuarios.definirIdade("U1", 15);

        assertThrows(IdadeInsuficienteException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));

        assertEquals(StatusExemplar.DISPONIVEL,
                acervo.listarExemplares("J1").get(0).status());
        assertEquals(0, usuarios.buscarUsuario("U1").emprestimosAtivos());
    }

    @Test
    @DisplayName("empréstimo permitido registra o empréstimo normalmente")
    void emprestimoPermitidoTemOsEfeitosDoContrato() throws BibliotecaException {
        usuarios.definirIdade("U1", 18);

        String id = locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA);

        assertFalse(id.isBlank());
        assertEquals(StatusExemplar.EMPRESTADO,
                acervo.listarExemplares("J1").get(0).status());
        assertEquals(1, usuarios.buscarUsuario("U1").emprestimosAtivos());
    }

    // ---- por fora do contrato ----

    @Test
    @DisplayName("o emprestar do contrato continua sem checar idade")
    void emprestarDoContratoNaoMudou() throws BibliotecaException {
        usuarios.definirIdade("U1", 10);

        assertDoesNotThrow(
                () -> locadora.emprestimos().emprestar("T-1", "U1", DIA));
    }

    @Test
    @DisplayName("IdadeInsuficienteException é uma OperacaoNaoPermitidaException")
    void excecaoHerdaDeOperacaoNaoPermitida() {
        assertThrows(OperacaoNaoPermitidaException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    // ---- ordem de verificação da extensão ----

    @Test
    @DisplayName("tombo inexistente vem antes da idade")
    void tomboInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-99", "U1", DIA));
    }

    @Test
    @DisplayName("usuário inexistente vem antes da idade")
    void usuarioInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U99", DIA));
    }

    @Test
    @DisplayName("parâmetros nulos ou em branco são dados inválidos")
    void parametrosInvalidos() {
        assertThrows(DadosInvalidosException.class,
                () -> locadora.emprestarComVerificacaoDeIdade(null, "U1", DIA));
        assertThrows(DadosInvalidosException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", " ", DIA));
        assertThrows(DadosInvalidosException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", null));
    }

    @Test
    @DisplayName("com idade suficiente, as regras do contrato continuam valendo")
    void regrasDoContratoDepoisDaIdade() throws BibliotecaException {
        usuarios.definirIdade("U1", 18);
        usuarios.desativarUsuario("U1");

        assertThrows(UsuarioInativoException.class,
                () -> locadora.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }

    // ---- definição da classificação e da idade ----

    @Test
    @DisplayName("definir classificação de jogo inexistente lança RecursoNaoEncontradoException")
    void classificacaoDeJogoInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> acervo.definirClassificacaoIndicativa("J99", 12));
    }

    @Test
    @DisplayName("classificação fora da escala lança DadosInvalidosException")
    void classificacaoForaDaEscala() {
        assertThrows(DadosInvalidosException.class,
                () -> acervo.definirClassificacaoIndicativa("J1", 15));
    }

    @Test
    @DisplayName("idade negativa lança DadosInvalidosException")
    void idadeNegativa() {
        assertThrows(DadosInvalidosException.class,
                () -> usuarios.definirIdade("U1", -1));
    }

    // ---- persistência ----

    @Test
    @DisplayName("classificação e idade sobrevivem a salvar e carregar")
    void classificacaoEIdadeSobrevivemAoCarregar() throws BibliotecaException {
        usuarios.definirIdade("U1", 15);
        locadora.salvar();

        Locadora recarregada = new Locadora();
        recarregada.carregar();

        assertThrows(IdadeInsuficienteException.class,
                () -> recarregada.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));

        ((DadosdoUsuario) recarregada.usuarios()).definirIdade("U1", 16);
        assertDoesNotThrow(
                () -> recarregada.emprestarComVerificacaoDeIdade("T-1", "U1", DIA));
    }
}