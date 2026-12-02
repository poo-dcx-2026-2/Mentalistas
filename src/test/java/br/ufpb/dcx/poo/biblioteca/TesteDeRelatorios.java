package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;

/** Cenário-base dos testes de relatório: biblioteca vazia e atalhos de montagem. */
abstract class TesteDeRelatorios {

    protected static final LocalDate SEGUNDA = LocalDate.of(2026, 11, 2);

    protected Biblioteca biblioteca;

    @BeforeEach
    void criarBibliotecaVazia() {
        biblioteca = Fabrica.novaBiblioteca();
    }

    /** Cadastra o item e n exemplares, com tombos codigo-1, codigo-2... */
    protected void item(String codigo, String titulo, String categoria, int exemplares)
            throws BibliotecaException {
        biblioteca.acervo().cadastrarItem(codigo, titulo, "Autor", categoria, 2020);
        for (int i = 1; i <= exemplares; i++) {
            biblioteca.acervo().adicionarExemplar(codigo, codigo + "-" + i);
        }
    }

    protected void usuario(String matricula) throws BibliotecaException {
        biblioteca.usuarios().cadastrarUsuario(matricula, "Usuário " + matricula);
    }

    protected void emprestar(String tombo, String matricula, LocalDate data)
            throws BibliotecaException {
        biblioteca.emprestimos().emprestar(tombo, matricula, data);
    }

    /** Empréstimo já devolvido no dia seguinte. */
    protected void emprestarEDevolver(String tombo, String matricula, LocalDate data)
            throws BibliotecaException {
        biblioteca.emprestimos().emprestar(tombo, matricula, data);
        biblioteca.emprestimos().devolver(tombo, data.plusDays(1));
    }

    /** O primeiro exemplar do item é emprestado e devolvido n vezes. */
    protected void emprestarEDevolverVezes(String codigo, String matricula, int vezes)
            throws BibliotecaException {
        for (int i = 1; i <= vezes; i++) {
            emprestarEDevolver(codigo + "-1", matricula, SEGUNDA.plusDays(i * 2L));
        }
    }
}