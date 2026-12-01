package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * As listas internas do acervo não podem ser alteradas de fora: toda mudança
 * passa pelos métodos que aplicam as regras (cadastrarItem, adicionarExemplar).
 */
class EncapsulamentoTest {

    private AcervoDeJogos acervo;

    @BeforeEach
    void criarAcervoComUmJogoEUmExemplar() throws BibliotecaException {
        acervo = new AcervoDeJogos();
        acervo.cadastrarItem("L1", "Carcassonne", "Wrede", "jogo", 2000);
        acervo.adicionarExemplar("L1", "T-1");
    }

    @Test
    @DisplayName("a lista de itens do acervo não aceita inclusão nem remoção")
    void listaDeItensEhSomenteLeitura() {
        Jogo intruso = new Jogo("X", "Intruso", "Autor", "jogo", 2020);

        assertThrows(UnsupportedOperationException.class,
                () -> acervo.itens().add(intruso));
        assertThrows(UnsupportedOperationException.class,
                () -> acervo.itens().clear());
        assertEquals(1, acervo.itens().size());
    }

    @Test
    @DisplayName("a lista de exemplares do jogo não aceita inclusão nem remoção")
    void listaDeExemplaresEhSomenteLeitura() {
        Jogo jogo = acervo.itens().get(0);
        Exemplar intruso = new Exemplar("T-X", jogo);

        assertThrows(UnsupportedOperationException.class,
                () -> jogo.getExemplares().add(intruso));
        assertThrows(UnsupportedOperationException.class,
                () -> jogo.getExemplares().remove(0));
        assertThrows(UnsupportedOperationException.class,
                () -> jogo.getExemplares().clear());
        assertEquals(1, jogo.getExemplares().size());
    }
}