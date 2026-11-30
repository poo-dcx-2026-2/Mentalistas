package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Teste de caracterização: toda operação que recebe um código, tombo ou
 * matrícula que não existe lança RecursoNaoEncontradoException. Protege a
 * refatoração que unificou a busca "localizar e lançar se não achar".
 */
class RecursoNaoEncontradoTest extends TesteDeBiblioteca {

    @Test
    @DisplayName("buscarItem de código inexistente")
    void buscarItem() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.acervo().buscarItem("L99"));
    }

    @Test
    @DisplayName("adicionarExemplar a item inexistente")
    void adicionarExemplar() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.acervo().adicionarExemplar("L99", "T-9"));
    }

    @Test
    @DisplayName("listarExemplares de item inexistente")
    void listarExemplares() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.acervo().listarExemplares("L99"));
    }

    @Test
    @DisplayName("baixarExemplar de tombo inexistente")
    void baixarExemplar() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.acervo().baixarExemplar("T-99"));
    }

    @Test
    @DisplayName("emprestar com tombo inexistente")
    void emprestarTomboInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().emprestar("T-99", ANA, SEGUNDA));
    }

    @Test
    @DisplayName("emprestar com matrícula inexistente")
    void emprestarMatriculaInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().emprestar("T-1", "9999", SEGUNDA));
    }

    @Test
    @DisplayName("devolver com tombo inexistente")
    void devolver() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().devolver("T-99", SEGUNDA));
    }

    @Test
    @DisplayName("listarEmprestimosDoUsuario com matrícula inexistente")
    void listarEmprestimosDoUsuario() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().listarEmprestimosDoUsuario("9999"));
    }

    @Test
    @DisplayName("reservar com item inexistente")
    void reservarItemInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().reservar("L99", ANA, SEGUNDA));
    }

    @Test
    @DisplayName("reservar com usuário inexistente")
    void reservarUsuarioInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().reservar("L1", "9999", SEGUNDA));
    }

    @Test
    @DisplayName("listarReservas de item inexistente")
    void listarReservas() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.emprestimos().listarReservas("L99"));
    }
}