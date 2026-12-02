package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * usuariosComAtraso (§3.1). Prazo de 14 dias: emprestado em SEGUNDA (2026-11-02), a data
 * prevista é 2026-11-16. No dia 16 ainda não há atraso; no dia 17 há.
 */
class UsuariosComAtrasoTest extends TesteDeRelatorios {

    private static final String ANA = "2026001";
    private static final String BRUNO = "2026002";
    private static final String CARLA = "2026003";

    private List<String> matriculasComAtrasoEm(LocalDate data) {
        return biblioteca.relatorios().usuariosComAtraso(data).stream()
                .map(UsuarioView::matricula)
                .toList();
    }

    @Test
    @DisplayName("data null é inválida")
    void dataNulaLancaDadosInvalidos() {
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.relatorios().usuariosComAtraso(null));
    }

    @Test
    @DisplayName("Sem empréstimos, ninguém está em atraso")
    void semEmprestimosDevolveListaVazia() throws BibliotecaException {
        usuario(ANA);

        assertTrue(matriculasComAtrasoEm(SEGUNDA.plusDays(100)).isEmpty());
    }

    @ParameterizedTest(name = "consulta {0} dia(s) após o empréstimo -> em atraso: {1}")
    @CsvSource({
            "0,  false",
            "13, false",
            "14, false",
            "15, true",
            "30, true"
    })
    @DisplayName("Fronteira: no dia da data prevista (14) ainda não há atraso; no dia seguinte (15) há")
    void fronteiraDaDataPrevista(int diasApos, boolean emAtraso) throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);

        List<String> esperado = emAtraso ? List.of(ANA) : List.of();

        assertEquals(esperado, matriculasComAtrasoEm(SEGUNDA.plusDays(diasApos)));
    }

    @Test
    @DisplayName("Empréstimo devolvido não conta, mesmo que tenha sido devolvido com atraso")
    void devolvidoNaoContaComoAtraso() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);
        biblioteca.emprestimos().devolver("L1-1", SEGUNDA.plusDays(20));

        assertTrue(matriculasComAtrasoEm(SEGUNDA.plusDays(30)).isEmpty());
    }

    @Test
    @DisplayName("Só entra quem tem empréstimo vencido; quem está em dia fica de fora")
    void soQuemEstaEmAtraso() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario(ANA);
        usuario(BRUNO);
        emprestar("L1-1", ANA, SEGUNDA);
        emprestar("L1-2", BRUNO, SEGUNDA.plusDays(10));

        // Dia 18: o de Ana venceu no dia 16; o de Bruno (emprestado no dia 10) vence só no dia 24
        assertEquals(List.of(ANA), matriculasComAtrasoEm(SEGUNDA.plusDays(18)));
    }

    @Test
    @DisplayName("Usuário com vários empréstimos atrasados aparece uma vez só")
    void usuarioComVariosAtrasosApareceUmaVez() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 3);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);
        emprestar("L1-2", ANA, SEGUNDA);
        emprestar("L1-3", ANA, SEGUNDA);

        assertEquals(List.of(ANA), matriculasComAtrasoEm(SEGUNDA.plusDays(30)));
    }

    @Test
    @DisplayName("Ordem de matrícula, e não a ordem em que os empréstimos foram feitos")
    void ordemDeMatricula() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 3);
        usuario(ANA);
        usuario(BRUNO);
        usuario(CARLA);
        emprestar("L1-1", CARLA, SEGUNDA);
        emprestar("L1-2", ANA, SEGUNDA);
        emprestar("L1-3", BRUNO, SEGUNDA);

        assertEquals(List.of(ANA, BRUNO, CARLA), matriculasComAtrasoEm(SEGUNDA.plusDays(30)));
    }

    @Test
    @DisplayName("Um atraso e uma devolução em dia do mesmo usuário: ele entra, pelo empréstimo aberto")
    void usuarioComUmAtrasoAbertoEUmDevolvidoEntra() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario(ANA);
        emprestarEDevolver("L1-1", ANA, SEGUNDA);
        emprestar("L1-2", ANA, SEGUNDA);

        assertEquals(List.of(ANA), matriculasComAtrasoEm(SEGUNDA.plusDays(30)));
    }

    @Test
    @DisplayName("A visão do usuário reflete o estado no momento da consulta")
    void visaoRefleteOEstadoAtual() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);
        emprestar("L1-2", ANA, SEGUNDA);

        UsuarioView visao = biblioteca.relatorios()
                .usuariosComAtraso(SEGUNDA.plusDays(30)).get(0);

        assertEquals(ANA, visao.matricula());
        assertEquals(2, visao.emprestimosAtivos());
    }
}