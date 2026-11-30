package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.OperacaoNaoPermitidaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.UsuarioInativoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** §3.1: desativarUsuario, reativarUsuario e UsuarioView.emprestimosAtivos. */
class UsuarioAtivacaoTest extends TesteDeBiblioteca {

    // ---------------- desativarUsuario ----------------

    @Test
    @DisplayName("desativar usuário ativo o torna inativo")
    void desativarUsuarioAtivo() throws BibliotecaException {
        biblioteca.usuarios().desativarUsuario(ANA);

        assertFalse(biblioteca.usuarios().buscarUsuario(ANA).ativo());
        assertTrue(biblioteca.usuarios().buscarUsuario(BRUNO).ativo());
    }

    @Test
    @DisplayName("desativar quem já está inativo não muda nada")
    void desativarUsuarioInativoEhIdempotente() throws BibliotecaException {
        biblioteca.usuarios().desativarUsuario(ANA);
        UsuarioView antes = biblioteca.usuarios().buscarUsuario(ANA);

        assertDoesNotThrow(() -> biblioteca.usuarios().desativarUsuario(ANA));

        assertEquals(antes, biblioteca.usuarios().buscarUsuario(ANA));
    }

    @Test
    @DisplayName("usuário com empréstimo ativo não pode ser desativado e nada muda")
    void desativarComEmprestimoAtivoEhRecusado() throws BibliotecaException {
        biblioteca.emprestimos().emprestar("T-1", ANA, SEGUNDA);

        assertThrows(OperacaoNaoPermitidaException.class,
                () -> biblioteca.usuarios().desativarUsuario(ANA));

        UsuarioView ana = biblioteca.usuarios().buscarUsuario(ANA);
        assertTrue(ana.ativo());
        assertEquals(1, ana.emprestimosAtivos());
    }

    @Test
    @DisplayName("depois de devolver o único empréstimo, o usuário pode ser desativado")
    void desativarDepoisDeDevolver() throws BibliotecaException {
        biblioteca.emprestimos().emprestar("T-1", ANA, SEGUNDA);
        biblioteca.emprestimos().devolver("T-1", SEGUNDA.plusDays(1));

        assertDoesNotThrow(() -> biblioteca.usuarios().desativarUsuario(ANA));

        assertFalse(biblioteca.usuarios().buscarUsuario(ANA).ativo());
    }

    @Test
    @DisplayName("desativar matrícula inexistente lança RecursoNaoEncontradoException")
    void desativarInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.usuarios().desativarUsuario("9999"));
    }

    @Test
    @DisplayName("desativar com matrícula nula, vazia ou em branco lança DadosInvalidosException")
    void desativarMatriculaInvalida() {
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.usuarios().desativarUsuario(null));
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.usuarios().desativarUsuario(""));
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.usuarios().desativarUsuario("   "));
    }

    // ---------------- reativarUsuario ----------------

    @Test
    @DisplayName("reativar usuário inativo o torna ativo")
    void reativarUsuarioInativo() throws BibliotecaException {
        biblioteca.usuarios().desativarUsuario(ANA);

        biblioteca.usuarios().reativarUsuario(ANA);

        assertTrue(biblioteca.usuarios().buscarUsuario(ANA).ativo());
    }

    @Test
    @DisplayName("reativar quem já está ativo não muda nada")
    void reativarUsuarioAtivoEhIdempotente() throws BibliotecaException {
        UsuarioView antes = biblioteca.usuarios().buscarUsuario(ANA);

        assertDoesNotThrow(() -> biblioteca.usuarios().reativarUsuario(ANA));

        assertEquals(antes, biblioteca.usuarios().buscarUsuario(ANA));
    }

    @Test
    @DisplayName("reativar matrícula inexistente lança RecursoNaoEncontradoException")
    void reativarInexistente() {
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.usuarios().reativarUsuario("9999"));
    }

    @Test
    @DisplayName("reativar com matrícula nula, vazia ou em branco lança DadosInvalidosException")
    void reativarMatriculaInvalida() {
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.usuarios().reativarUsuario(null));
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.usuarios().reativarUsuario(""));
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.usuarios().reativarUsuario("   "));
    }

    // ---------------- efeitos no resto do sistema ----------------

    @Test
    @DisplayName("usuário inativo não empresta; depois de reativado, empresta")
    void usuarioReativadoVoltaAEmprestar() throws BibliotecaException {
        biblioteca.usuarios().desativarUsuario(BRUNO);

        assertThrows(UsuarioInativoException.class,
                () -> biblioteca.emprestimos().emprestar("T-1", BRUNO, SEGUNDA));

        biblioteca.usuarios().reativarUsuario(BRUNO);

        assertDoesNotThrow(
                () -> biblioteca.emprestimos().emprestar("T-1", BRUNO, SEGUNDA));
    }

    @Test
    @DisplayName("emprestimosAtivos acompanha empréstimos e devoluções")
    void emprestimosAtivosRefleteOsNaoDevolvidos() throws BibliotecaException {
        biblioteca.acervo().adicionarExemplar("L1", "T-2");
        assertEquals(0, biblioteca.usuarios().buscarUsuario(ANA).emprestimosAtivos());

        biblioteca.emprestimos().emprestar("T-1", ANA, SEGUNDA);
        assertEquals(1, biblioteca.usuarios().buscarUsuario(ANA).emprestimosAtivos());

        biblioteca.emprestimos().emprestar("T-2", ANA, SEGUNDA);
        assertEquals(2, biblioteca.usuarios().buscarUsuario(ANA).emprestimosAtivos());

        biblioteca.emprestimos().devolver("T-1", SEGUNDA.plusDays(1));
        assertEquals(1, biblioteca.usuarios().buscarUsuario(ANA).emprestimosAtivos());

        List<UsuarioView> todos = biblioteca.usuarios().listarUsuarios();
        assertEquals(1, todos.stream()
                .filter(u -> u.matricula().equals(ANA))
                .findFirst().orElseThrow().emprestimosAtivos());
    }

    // Decisão 6 do docs/decisoes.md: as reservas de quem é desativado são mantidas.
    @Test
    @DisplayName("desativar usuário mantém a reserva dele na fila")
    void reservaDeUsuarioDesativadoEhMantida() throws BibliotecaException {
        biblioteca.emprestimos().emprestar("T-1", ANA, SEGUNDA);
        biblioteca.emprestimos().reservar("L1", BRUNO, SEGUNDA);

        biblioteca.usuarios().desativarUsuario(BRUNO);

        assertEquals(List.of(BRUNO), matriculasDaFila("L1"));
    }

    @Test
    @DisplayName("exemplar separado para usuário inativo só é emprestado depois da reativação")
    void exemplarSeparadoParaInativoEsperaAReativacao() throws BibliotecaException {
        biblioteca.emprestimos().emprestar("T-1", ANA, SEGUNDA);
        biblioteca.emprestimos().reservar("L1", BRUNO, SEGUNDA);
        biblioteca.usuarios().desativarUsuario(BRUNO);
        biblioteca.emprestimos().devolver("T-1", SEGUNDA.plusDays(1));

        assertThrows(UsuarioInativoException.class,
                () -> biblioteca.emprestimos()
                        .emprestar("T-1", BRUNO, SEGUNDA.plusDays(2)));

        biblioteca.usuarios().reativarUsuario(BRUNO);

        assertDoesNotThrow(() -> biblioteca.emprestimos()
                .emprestar("T-1", BRUNO, SEGUNDA.plusDays(2)));
        assertTrue(matriculasDaFila("L1").isEmpty());
    }
}