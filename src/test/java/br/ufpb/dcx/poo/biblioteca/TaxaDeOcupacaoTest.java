package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** taxaDeOcupacaoDoAcervo (§3.1): EMPRESTADO / (todos menos INDISPONIVEL); sem divisor, 0.0. */
class TaxaDeOcupacaoTest extends TesteDeRelatorios {

    private static final double DELTA = 1e-9;

    /** Três usuários para espalhar os empréstimos sem passar do limite de 3 por usuário. */
    private void tresUsuarios() throws BibliotecaException {
        usuario("U1");
        usuario("U2");
        usuario("U3");
    }

    @Test
    @DisplayName("Fronteira do divisor: acervo vazio -> 0.0, sem divisão por zero")
    void acervoVazio() {
        assertEquals(0.0, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @Test
    @DisplayName("Fronteira do divisor: item cadastrado sem nenhum exemplar -> 0.0")
    void itemSemExemplares() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 0);

        assertEquals(0.0, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @Test
    @DisplayName("Fronteira do divisor: todos os exemplares baixados -> 0.0")
    void todosBaixados() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        biblioteca.acervo().baixarExemplar("L1-1");
        biblioteca.acervo().baixarExemplar("L1-2");

        assertEquals(0.0, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @Test
    @DisplayName("Fronteira superior: todos os exemplares em circulação emprestados -> 1.0")
    void todosEmprestados() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario("U1");
        emprestar("L1-1", "U1", SEGUNDA);
        emprestar("L1-2", "U1", SEGUNDA);

        assertEquals(1.0, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @Test
    @DisplayName("Exemplar baixado não entra no divisor: 1 emprestado de 3 em circulação (4 no total)")
    void baixadoNaoContaNoDivisor() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 4);
        usuario("U1");
        biblioteca.acervo().baixarExemplar("L1-4");
        emprestar("L1-1", "U1", SEGUNDA);

        assertEquals(1.0 / 3.0, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @Test
    @DisplayName("Exemplar devolvido deixa de contar como emprestado")
    void devolvidoNaoContaComoEmprestado() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario("U1");
        emprestarEDevolver("L1-1", "U1", SEGUNDA);

        assertEquals(0.0, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @Test
    @DisplayName("A taxa soma exemplares de itens diferentes")
    void somaExemplaresDeItensDiferentes() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        item("L2", "Dixit", "Festa", 3);
        usuario("U1");
        emprestar("L2-1", "U1", SEGUNDA);

        assertEquals(0.25, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }

    @ParameterizedTest(name = "{0} exemplares, {1} emprestados -> taxa {2}")
    @CsvSource({
            "2, 0, 0.0",
            "2, 1, 0.5",
            "4, 1, 0.25",
            "3, 3, 1.0",
            "5, 4, 0.8"
    })
    void taxaParaVariasProporcoes(int exemplares, int emprestados, double esperada)
            throws BibliotecaException {
        item("L1", "Catan", "Estratégia", exemplares);
        tresUsuarios();
        for (int i = 1; i <= emprestados; i++) {
            emprestar("L1-" + i, "U" + (1 + i % 3), SEGUNDA);
        }

        assertEquals(esperada, biblioteca.relatorios().taxaDeOcupacaoDoAcervo(), DELTA);
    }
}