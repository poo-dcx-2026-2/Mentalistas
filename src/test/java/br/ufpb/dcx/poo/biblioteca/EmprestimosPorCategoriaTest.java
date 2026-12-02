package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** emprestimosPorCategoria (§3.1): chave em minúsculas, ativos e devolvidos, sem categoria vazia. */
class EmprestimosPorCategoriaTest extends TesteDeRelatorios {

    private static final String ANA = "2026001";

    @Test
    @DisplayName("Fronteira: zero empréstimos -> mapa vazio, mesmo com itens cadastrados")
    void semEmprestimosDevolveMapaVazio() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);

        assertTrue(biblioteca.relatorios().emprestimosPorCategoria().isEmpty());
    }

    @Test
    @DisplayName("Conta empréstimos ativos e devolvidos da mesma categoria")
    void somaAtivosEDevolvidos() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        usuario(ANA);
        emprestarEDevolver("L1-1", ANA, SEGUNDA);
        emprestar("L1-2", ANA, SEGUNDA);

        assertEquals(Map.of("estratégia", 2L),
                biblioteca.relatorios().emprestimosPorCategoria());
    }

    @Test
    @DisplayName("Partição: 'Livro', 'livro' e 'LIVRO' somam na mesma chave")
    void categoriasComMaiusculasDiferentesSomamJuntas() throws BibliotecaException {
        item("L1", "Um", "Livro", 1);
        item("L2", "Dois", "livro", 1);
        item("L3", "Três", "LIVRO", 1);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);
        emprestar("L2-1", ANA, SEGUNDA);
        emprestar("L3-1", ANA, SEGUNDA);

        assertEquals(Map.of("livro", 3L),
                biblioteca.relatorios().emprestimosPorCategoria());
    }

    @Test
    @DisplayName("Categoria sem empréstimo não aparece no mapa")
    void categoriaSemEmprestimoNaoAparece() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        item("L2", "Dixit", "Festa", 1);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);

        Map<String, Long> relatorio = biblioteca.relatorios().emprestimosPorCategoria();

        assertEquals(Map.of("estratégia", 1L), relatorio);
    }

    @Test
    @DisplayName("Decisão da equipe: item sem categoria (null) fica fora do mapa")
    void itemSemCategoriaFicaForaDoMapa() throws BibliotecaException {
        item("L1", "Sem categoria", null, 1);
        item("L2", "Catan", "Estratégia", 1);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);
        emprestar("L2-1", ANA, SEGUNDA);

        assertEquals(Map.of("estratégia", 1L),
                biblioteca.relatorios().emprestimosPorCategoria());
    }

    @ParameterizedTest(name = "categoria cadastrada \"{0}\" vira a chave \"{1}\"")
    @CsvSource({
            "Livro,        livro",
            "LIVRO,        livro",
            "livro,        livro",
            "Estratégia,   estratégia",
            "Jogo de Mesa, jogo de mesa"
    })
    void chaveDoMapaEstaEmMinusculas(String cadastrada, String chave)
            throws BibliotecaException {
        item("L1", "Qualquer", cadastrada, 1);
        usuario(ANA);
        emprestar("L1-1", ANA, SEGUNDA);

        assertEquals(Map.of(chave, 1L),
                biblioteca.relatorios().emprestimosPorCategoria());
    }
}