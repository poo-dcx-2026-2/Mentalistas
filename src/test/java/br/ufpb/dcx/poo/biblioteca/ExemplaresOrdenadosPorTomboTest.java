package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.ExemplarView;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Defeito apontado na devolutiva da E1: listarExemplares devolvia os exemplares na
 * ordem em que foram adicionados, e não ordenados por tombo.
 */
class ExemplaresOrdenadosPorTomboTest {

    private Biblioteca biblioteca;

    @BeforeEach
    void criarBiblioteca() throws BibliotecaException {
        biblioteca = Fabrica.novaBiblioteca();
        biblioteca.acervo().cadastrarItem("L1", "Catan", "Teuber", "Estratégia", 1995);
        biblioteca.acervo().cadastrarItem("L2", "Azul", "Kiesling", "Estratégia", 2017);
    }

    private List<String> tombosDe(String codigo) throws BibliotecaException {
        return biblioteca.acervo().listarExemplares(codigo).stream()
                .map(ExemplarView::tombo)
                .toList();
    }

    @Test
    @DisplayName("Exemplares adicionados fora de ordem saem ordenados por tombo")
    void saemOrdenadosPorTombo() throws BibliotecaException {
        biblioteca.acervo().adicionarExemplar("L1", "T-3");
        biblioteca.acervo().adicionarExemplar("L1", "T-1");
        biblioteca.acervo().adicionarExemplar("L1", "T-2");

        assertEquals(List.of("T-1", "T-2", "T-3"), tombosDe("L1"));
    }

    @Test
    @DisplayName("Exemplares já em ordem continuam em ordem")
    void jaEmOrdemContinuamEmOrdem() throws BibliotecaException {
        biblioteca.acervo().adicionarExemplar("L1", "T-1");
        biblioteca.acervo().adicionarExemplar("L1", "T-2");

        assertEquals(List.of("T-1", "T-2"), tombosDe("L1"));
    }

    @Test
    @DisplayName("Fronteira: um único exemplar e nenhum exemplar")
    void umEZeroExemplares() throws BibliotecaException {
        assertTrue(tombosDe("L1").isEmpty());

        biblioteca.acervo().adicionarExemplar("L1", "T-1");

        assertEquals(List.of("T-1"), tombosDe("L1"));
    }

    @Test
    @DisplayName("A ordenação vale por item: tombos de outro item não entram na lista")
    void ordenacaoVaiPorItem() throws BibliotecaException {
        biblioteca.acervo().adicionarExemplar("L1", "B-2");
        biblioteca.acervo().adicionarExemplar("L2", "A-1");
        biblioteca.acervo().adicionarExemplar("L1", "B-1");

        assertEquals(List.of("B-1", "B-2"), tombosDe("L1"));
        assertEquals(List.of("A-1"), tombosDe("L2"));
    }

    @Test
    @DisplayName("Ordenar não perde o status: exemplar baixado continua INDISPONIVEL")
    void ordenarMantemOStatus() throws BibliotecaException {
        biblioteca.acervo().adicionarExemplar("L1", "T-2");
        biblioteca.acervo().adicionarExemplar("L1", "T-1");
        biblioteca.acervo().baixarExemplar("T-2");

        List<ExemplarView> exemplares = biblioteca.acervo().listarExemplares("L1");

        assertEquals("T-1", exemplares.get(0).tombo());
        assertEquals(StatusExemplar.DISPONIVEL, exemplares.get(0).status());
        assertEquals("T-2", exemplares.get(1).tombo());
        assertEquals(StatusExemplar.INDISPONIVEL, exemplares.get(1).status());
    }
}