package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class JogoTest {

    @Test
    @DisplayName("adicionarExemplar cria um exemplar DISPONIVEL ligado ao próprio jogo")
    void adicionarExemplarCriaExemplarDoJogo() {
        Jogo jogo = new Jogo("L1", "Carcassonne", "Wrede", "jogo", 2000);

        Exemplar criado = jogo.adicionarExemplar("T-1");

        assertEquals("T-1", criado.getTombo());
        assertEquals(StatusExemplar.DISPONIVEL, criado.getStatus());
        assertSame(jogo, criado.getItem());
        assertEquals(1, jogo.getExemplares().size());
        assertSame(criado, jogo.getExemplares().get(0));
    }
}