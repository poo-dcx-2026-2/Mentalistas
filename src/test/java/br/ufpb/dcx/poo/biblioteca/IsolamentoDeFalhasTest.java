package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoDuplicadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Uma operação que falha não pode deixar resíduo: depois da exceção, itens, exemplares e
 * usuários continuam exatamente como estavam antes.
 */
class IsolamentoDeFalhasTest {

    private Biblioteca biblioteca;

    @BeforeEach
    void criarBibliotecaComDadosIniciais() throws BibliotecaException {
        biblioteca = Fabrica.novaBiblioteca();
        biblioteca.acervo().cadastrarItem("L1", "Catan", "Teuber", "Estratégia", 1995);
        biblioteca.acervo().cadastrarItem("L2", "Azul", "Kiesling", "Estratégia", 2017);
        biblioteca.acervo().adicionarExemplar("L1", "T-1");
        biblioteca.acervo().adicionarExemplar("L2", "T-2");
        biblioteca.usuarios().cadastrarUsuario("2026001", "Ana");
    }

    /** Tudo o que o contrato deixa observar do acervo e dos usuários. */
    private List<Object> fotografia() throws BibliotecaException {
        return List.of(
                biblioteca.acervo().listarItens(),
                biblioteca.acervo().listarExemplares("L1"),
                biblioteca.acervo().listarExemplares("L2"),
                biblioteca.usuarios().listarUsuarios());
    }

    @Test
    @DisplayName("Ano futuro: lança exceção e o item não é cadastrado")
    void anoFuturoNaoDeixaResiduo() throws BibliotecaException {
        List<Object> antes = fotografia();
        int anoQueVem = Year.now().getValue() + 1;

        assertThrows(DadosInvalidosException.class, () ->
                biblioteca.acervo().cadastrarItem("L3", "Futuro", "X", "Jogo", anoQueVem));

        assertEquals(antes, fotografia());
    }

    @Test
    @DisplayName("Fronteira: o ano atual é aceito; só o ano seguinte é recusado")
    void anoAtualEhAceito() throws BibliotecaException {
        biblioteca.acervo().cadastrarItem("L3", "Deste ano", "X", "Jogo", Year.now().getValue());

        assertEquals(3, biblioteca.acervo().listarItens().size());
    }

    @Test
    @DisplayName("Código de item repetido: lança exceção e o item original não muda")
    void codigoRepetidoNaoDeixaResiduo() throws BibliotecaException {
        List<Object> antes = fotografia();

        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.acervo().cadastrarItem("L1", "Impostor", "Y", "Outra", 2000));

        assertEquals(antes, fotografia());
        assertEquals("Catan", biblioteca.acervo().buscarItem("L1").titulo());
    }

    @Test
    @DisplayName("Tombo repetido (no mesmo item ou em outro): lança exceção e nada é adicionado")
    void tomboRepetidoNaoDeixaResiduo() throws BibliotecaException {
        List<Object> antes = fotografia();

        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.acervo().adicionarExemplar("L1", "T-1"));
        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.acervo().adicionarExemplar("L2", "T-1"));

        assertEquals(antes, fotografia());
    }

    @Test
    @DisplayName("Nome em branco: lança exceção e o usuário não é cadastrado")
    void nomeEmBrancoNaoDeixaResiduo() throws BibliotecaException {
        List<Object> antes = fotografia();

        assertThrows(DadosInvalidosException.class, () ->
                biblioteca.usuarios().cadastrarUsuario("2026002", "   "));
        assertThrows(DadosInvalidosException.class, () ->
                biblioteca.usuarios().cadastrarUsuario("2026003", ""));

        assertEquals(antes, fotografia());
    }

    @Test
    @DisplayName("Matrícula repetida: lança exceção e o usuário original não muda")
    void matriculaRepetidaNaoDeixaResiduo() throws BibliotecaException {
        List<Object> antes = fotografia();

        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.usuarios().cadastrarUsuario("2026001", "Outra Ana"));

        assertEquals(antes, fotografia());
        assertEquals("Ana", biblioteca.usuarios().buscarUsuario("2026001").nome());
    }

    @Test
    @DisplayName("Depois de uma falha, o mesmo cadastro com dados corretos funciona")
    void cadastroCorretoFuncionaDepoisDeFalha() throws BibliotecaException {
        assertThrows(DadosInvalidosException.class, () ->
                biblioteca.usuarios().cadastrarUsuario("2026002", ""));

        biblioteca.usuarios().cadastrarUsuario("2026002", "Bruno");

        assertEquals("Bruno", biblioteca.usuarios().buscarUsuario("2026002").nome());
    }
}