package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Persistência e relatórios juntos: salvar() e carregar() em outra biblioteca
 * precisam dar os mesmos relatórios. Cobre também o caso de carregar() trocar
 * os objetos internos (por isso relatorios() é pedido depois de carregar).
 */
class RelatoriosAposCarregarTest extends TesteDeRelatorios {

    private static final LocalDate DEPOIS_DO_PRAZO = SEGUNDA.plusDays(30);

    @TempDir
    Path pasta;

    @BeforeEach
    void apontarOsDadosParaAPastaTemporaria() {
        System.setProperty("biblioteca.dados", pasta.toString());
    }

    @AfterEach
    void desfazerAPropriedade() {
        System.clearProperty("biblioteca.dados");
    }

    private void montarCenario() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        item("L2", "azul", "estratégia", 1);
        item("L3", "Dixit", "Festa", 3);
        item("L4", "Sem categoria", null, 1);
        usuario("U1");
        usuario("U2");

        emprestarEDevolverVezes("L1", "U1", 2);
        emprestar("L1-2", "U1", SEGUNDA);
        emprestar("L2-1", "U2", SEGUNDA.plusDays(5));
        emprestar("L4-1", "U2", SEGUNDA);
        biblioteca.acervo().baixarExemplar("L3-3");
    }

    @Test
    @DisplayName("Uma biblioteca carregada do disco dá os mesmos quatro relatórios da original")
    void relatoriosIguaisAposSalvarECarregar() throws BibliotecaException {
        montarCenario();
        biblioteca.salvar();

        Biblioteca carregada = Fabrica.novaBiblioteca();
        carregada.carregar();

        var original = biblioteca.relatorios();
        var depois = carregada.relatorios();

        assertEquals(original.emprestimosPorCategoria(), depois.emprestimosPorCategoria());
        assertEquals(original.taxaDeOcupacaoDoAcervo(), depois.taxaDeOcupacaoDoAcervo(), 1e-9);
        assertEquals(original.itensMaisEmprestados(10), depois.itensMaisEmprestados(10));
        assertEquals(original.usuariosComAtraso(DEPOIS_DO_PRAZO),
                depois.usuariosComAtraso(DEPOIS_DO_PRAZO));
    }

    @Test
    @DisplayName("carregar() na mesma instância: relatorios() pedido depois enxerga o estado carregado")
    void relatoriosPedidosDepoisDeCarregarEnxergamOEstadoCarregado() throws BibliotecaException {
        montarCenario();
        biblioteca.salvar();
        var esperado = biblioteca.relatorios().emprestimosPorCategoria();

        Biblioteca outra = Fabrica.novaBiblioteca();
        outra.carregar();

        assertEquals(esperado, outra.relatorios().emprestimosPorCategoria());
    }

    @Test
    @DisplayName("Fronteira: carregar de pasta vazia dá relatórios de acervo vazio")
    void pastaVaziaDaRelatoriosVazios() throws BibliotecaException {
        Biblioteca carregada = Fabrica.novaBiblioteca();
        carregada.carregar();

        var r = carregada.relatorios();

        assertEquals(0, r.emprestimosPorCategoria().size());
        assertEquals(0.0, r.taxaDeOcupacaoDoAcervo(), 1e-9);
        assertEquals(0, r.itensMaisEmprestados(5).size());
        assertEquals(0, r.usuariosComAtraso(DEPOIS_DO_PRAZO).size());
    }
}