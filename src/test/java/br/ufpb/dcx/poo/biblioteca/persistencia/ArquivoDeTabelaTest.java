package br.ufpb.dcx.poo.biblioteca.persistencia;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArquivoDeTabelaTest {

    @TempDir
    Path pasta;

    private ArquivoDeTabela tabela() {
        return new ArquivoDeTabela(pasta, "tabela.txt", 3);
    }

    private void gravarEPublicar(List<String[]> registros) throws PersistenciaException {
        ArquivoDeTabela t = tabela();
        t.gravarTemporario(registros);
        t.publicar();
    }

    @Test
    @DisplayName("registros gravados voltam iguais, inclusive campos vazios")
    void idaEVolta() throws PersistenciaException {
        gravarEPublicar(List.<String[]>of(
                new String[] {"a", "", "c"},
                new String[] {"", "", ""}));

        List<String[]> lidos = tabela().ler();

        assertEquals(2, lidos.size());
        assertEquals(List.of("a", "", "c"), List.of(lidos.get(0)));
        assertEquals(List.of("", "", ""), List.of(lidos.get(1)));
    }

    @Test
    @DisplayName("arquivo ausente equivale a tabela vazia")
    void arquivoAusente() throws PersistenciaException {
        assertTrue(tabela().ler().isEmpty());
    }

    @Test
    @DisplayName("linha com número errado de campos lança PersistenciaException")
    void linhaMalFormada() throws IOException {
        Files.writeString(pasta.resolve("tabela.txt"), "a;b\n");

        assertThrows(PersistenciaException.class, () -> tabela().ler());
    }

    @Test
    @DisplayName("o arquivo definitivo só muda quando o temporário é publicado")
    void definitivoSoMudaNaPublicacao() throws PersistenciaException {
        gravarEPublicar(List.<String[]>of(new String[] {"v1", "x", "y"}));

        ArquivoDeTabela t = tabela();
        t.gravarTemporario(List.<String[]>of(new String[] {"v2", "x", "y"}));
        assertEquals("v1", t.ler().get(0)[0]);

        t.publicar();
        assertEquals("v2", t.ler().get(0)[0]);
    }

    @Test
    @DisplayName("descartar apaga o temporário e preserva o definitivo")
    void descartarTemporario() throws PersistenciaException {
        gravarEPublicar(List.<String[]>of(new String[] {"v1", "x", "y"}));

        ArquivoDeTabela t = tabela();
        t.gravarTemporario(List.<String[]>of(new String[] {"v2", "x", "y"}));
        t.descartarTemporario();

        assertFalse(Files.exists(pasta.resolve("tabela.txt.tmp")));
        assertEquals("v1", t.ler().get(0)[0]);
    }

    @Test
    @DisplayName("campo de texto nulo e texto com separador sobrevivem à codificação")
    void campoDeTexto() throws PersistenciaException {
        assertNull(CampoDeTexto.decodificar(CampoDeTexto.codificar(null)));
        assertEquals("a;b\nç", CampoDeTexto.decodificar(CampoDeTexto.codificar("a;b\nç")));
        assertEquals("", CampoDeTexto.decodificar(CampoDeTexto.codificar("")));
    }
}
