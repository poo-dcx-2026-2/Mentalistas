package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** itensMaisEmprestados (§3.1): mais empréstimos primeiro, empate por título, n inválido lança exceção. */
class ItensMaisEmprestadosTest extends TesteDeRelatorios {

    private static final String ANA = "2026001";

    private List<String> titulos(int n) {
        return biblioteca.relatorios().itensMaisEmprestados(n).stream()
                .map(ItemView::titulo)
                .toList();
    }

    /** Catan com 3 empréstimos, Azul com 2, Dixit com 1 (todos devolvidos). */
    private void tresItensComPopularidadesDiferentes() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        item("L2", "Azul", "Estratégia", 1);
        item("L3", "Dixit", "Festa", 1);
        usuario(ANA);
        emprestarEDevolverVezes("L1", ANA, 3);
        emprestarEDevolverVezes("L2", ANA, 2);
        emprestarEDevolverVezes("L3", ANA, 1);
    }

    @ParameterizedTest(name = "n = {0} lança DadosInvalidosException")
    @ValueSource(ints = {0, -1, -100})
    @DisplayName("Fronteira: n <= 0 é inválido (0 é o limite; -1 é o vizinho abaixo)")
    void nInvalidoLancaDadosInvalidos(int n) {
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.relatorios().itensMaisEmprestados(n));
    }

    @Test
    @DisplayName("Fronteira: n = 1 é o menor n válido, mesmo sem nenhum item")
    void nIgualAUmEhValidoComAcervoVazio() {
        assertTrue(biblioteca.relatorios().itensMaisEmprestados(1).isEmpty());
    }

    @Test
    @DisplayName("Item sem nenhum empréstimo não aparece, mesmo havendo vaga em n")
    void itemSemEmprestimoNaoAparece() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        item("L2", "Nunca emprestado", "Festa", 1);
        usuario(ANA);
        emprestarEDevolverVezes("L1", ANA, 1);

        assertEquals(List.of("Catan"), titulos(5));
    }

    @Test
    @DisplayName("Ordena do mais para o menos emprestado")
    void ordenaPorQuantidadeDecrescente() throws BibliotecaException {
        tresItensComPopularidadesDiferentes();

        assertEquals(List.of("Catan", "Azul", "Dixit"), titulos(3));
    }

    @Test
    @DisplayName("Conta empréstimos ativos e devolvidos juntos")
    void contaAtivosEDevolvidos() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        item("L2", "Azul", "Estratégia", 1);
        usuario(ANA);
        emprestarEDevolver("L1-1", ANA, SEGUNDA);
        emprestar("L1-2", ANA, SEGUNDA);
        emprestarEDevolverVezes("L2", ANA, 1);

        assertEquals(List.of("Catan", "Azul"), titulos(2));
    }

    @Test
    @DisplayName("Empate: título em ordem alfabética, ignorando maiúsculas")
    void empatePorTituloIgnoraMaiusculas() throws BibliotecaException {
        item("L1", "bravo", "Festa", 1);
        item("L2", "Alfa", "Festa", 1);
        item("L3", "CHARLIE", "Festa", 1);
        usuario(ANA);
        emprestarEDevolverVezes("L1", ANA, 1);
        emprestarEDevolverVezes("L2", ANA, 1);
        emprestarEDevolverVezes("L3", ANA, 1);

        // A ordem natural de String daria Alfa, CHARLIE, bravo
        assertEquals(List.of("Alfa", "bravo", "CHARLIE"), titulos(3));
    }

    @Test
    @DisplayName("Havendo menos itens com empréstimo que n, devolve os que houver")
    void menosItensQueNDevolveOsQueHouver() throws BibliotecaException {
        tresItensComPopularidadesDiferentes();

        assertEquals(3, titulos(10).size());
    }

    @Test
    @DisplayName("A visão devolvida reflete o estado no momento da consulta")
    void visaoRefleteOEstadoAtual() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);

        ItemView visao = biblioteca.relatorios().itensMaisEmprestados(1).get(0);

        assertEquals("L1", visao.codigo());
        assertEquals(2, visao.totalDeExemplares());
        assertEquals(1, visao.exemplaresDisponiveis());
    }

    @ParameterizedTest(name = "n = {0} -> {1}")
    @CsvSource(delimiter = ';', value = {
            "1;Catan",
            "2;Catan|Azul",
            "3;Catan|Azul|Dixit",
            "10;Catan|Azul|Dixit"
    })
    @DisplayName("Fronteira: n = 1 contra n = 2 e n maior que o número de itens")
    void limitaAosNPrimeiros(int n, String esperados) throws BibliotecaException {
        tresItensComPopularidadesDiferentes();

        assertEquals(Arrays.asList(esperados.split("\\|")), titulos(n));
    }
}