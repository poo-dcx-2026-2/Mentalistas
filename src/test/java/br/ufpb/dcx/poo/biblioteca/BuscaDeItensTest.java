package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** buscarPorTitulo, buscarPorCategoria e as contagens de exemplares nas visões. */
class BuscaDeItensTest {

    private static final LocalDate DIA = LocalDate.of(2026, 11, 2);

    private Biblioteca biblioteca;

    @BeforeEach
    void criarAcervoComTresItens() throws BibliotecaException {
        biblioteca = Fabrica.novaBiblioteca();

        biblioteca.acervo().cadastrarItem("L1", "Java Efetivo", "Bloch", "Livro", 2019);
        biblioteca.acervo().cadastrarItem("L2", "java Básico", "Autor", "livro", 2020);
        biblioteca.acervo().cadastrarItem("L3", "Código Limpo", "Martin", "Livro", 2009);

        biblioteca.acervo().adicionarExemplar("L1", "T-1");
        biblioteca.acervo().adicionarExemplar("L1", "T-2");
        biblioteca.acervo().adicionarExemplar("L2", "T-3");

        biblioteca.usuarios().cadastrarUsuario("2026001", "Ana");
    }

    private List<String> codigos(List<ItemView> itens) {
        return itens.stream().map(ItemView::codigo).toList();
    }

    // ---- caracterização: já é assim e deve continuar (verde antes e depois) ----

    @Test
    @DisplayName("busca por título ignora maiúsculas e minúsculas")
    void tituloIgnoraMaiusculas() {
        assertEquals(2, biblioteca.acervo().buscarPorTitulo("JAVA").size());
        assertEquals(1, biblioteca.acervo().buscarPorTitulo("limpo").size());
        assertTrue(biblioteca.acervo().buscarPorTitulo("inexistente").isEmpty());
    }

    @Test
    @DisplayName("busca por categoria ignora maiúsculas e minúsculas")
    void categoriaIgnoraMaiusculas() {
        assertEquals(3, biblioteca.acervo().buscarPorCategoria("LIVRO").size());
    }

    @Test
    @DisplayName("as buscas devolvem as mesmas visões que buscarItem, com total e disponíveis certos")
    void visoesDasBuscasConferemComBuscarItem() throws BibliotecaException {
        biblioteca.emprestimos().emprestar("T-1", "2026001", DIA);
        biblioteca.acervo().baixarExemplar("T-2");

        ItemView l1 = biblioteca.acervo().buscarItem("L1");
        assertEquals(2, l1.totalDeExemplares());
        assertEquals(0, l1.exemplaresDisponiveis());

        ItemView l2 = biblioteca.acervo().buscarItem("L2");
        assertEquals(1, l2.totalDeExemplares());
        assertEquals(1, l2.exemplaresDisponiveis());

        assertEquals(l1, biblioteca.acervo().buscarPorTitulo("Efetivo").get(0));
        assertEquals(l2, biblioteca.acervo().buscarPorTitulo("Básico").get(0));
        assertTrue(biblioteca.acervo().buscarPorCategoria("livro").contains(l1));
        assertTrue(biblioteca.acervo().listarItens().contains(l2));
    }

    @Test
    @DisplayName("listarItens continua ordenado por título, sem diferenciar maiúsculas")
    void listarItensOrdenado() {
        assertEquals(List.of("L3", "L2", "L1"),
                codigos(biblioteca.acervo().listarItens()));
    }

    // ---- defeitos: falham antes da correção ----

    @Test
    @DisplayName("busca por título também ordena por título, sem diferenciar maiúsculas")
    void tituloOrdenaPorTitulo() {
        // "java Básico" vem antes de "Java Efetivo", embora L1 tenha sido cadastrado primeiro
        assertEquals(List.of("L2", "L1"),
                codigos(biblioteca.acervo().buscarPorTitulo("java")));
    }

    @Test
    @DisplayName("busca por título com texto nulo lança DadosInvalidosException")
    void tituloNulo() {
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.acervo().buscarPorTitulo(null));
    }

    @Test
    @DisplayName("busca por categoria ignora item sem categoria em vez de quebrar")
    void categoriaIgnoraItemSemCategoria() throws BibliotecaException {
        biblioteca.acervo().cadastrarItem("L9", "Sem categoria", null, null, 2000);

        List<ItemView> livros = biblioteca.acervo().buscarPorCategoria("livro");

        assertEquals(3, livros.size());
        assertFalse(codigos(livros).contains("L9"));
    }
}