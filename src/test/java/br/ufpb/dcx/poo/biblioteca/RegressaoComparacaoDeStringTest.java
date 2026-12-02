package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoDuplicadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proteção contra comparar String com == em vez de equals (defeito apontado na
 * devolutiva da E1). Literais iguais são o mesmo objeto, então um == "funciona" nos testes
 * comuns. Aqui código, tombo e matrícula são montados em tempo de execução: têm o mesmo
 * conteúdo, mas são objetos diferentes.
 */
class RegressaoComparacaoDeStringTest {

    private static final LocalDate DIA = LocalDate.of(2026, 11, 2);

    private Biblioteca biblioteca;

    /** Mesmo conteúdo do texto recebido, mas garantidamente outro objeto String. */
    private static String copia(String texto) {
        String nova = new StringBuilder(texto).toString();
        assertNotSame(texto, nova);
        return nova;
    }

    @BeforeEach
    void criarBiblioteca() throws BibliotecaException {
        biblioteca = Fabrica.novaBiblioteca();
        biblioteca.acervo().cadastrarItem("L1", "Catan", "Teuber", "Estratégia", 1995);
        biblioteca.acervo().adicionarExemplar("L1", "T-1");
        biblioteca.usuarios().cadastrarUsuario("2026001", "Ana");
    }

    @Test
    @DisplayName("Buscar item e usuário com texto montado em tempo de execução")
    void buscasComTextoMontado() throws BibliotecaException {
        assertEquals("Catan", biblioteca.acervo().buscarItem(copia("L1")).titulo());
        assertEquals("Ana", biblioteca.usuarios().buscarUsuario(copia("2026001")).nome());
    }

    @Test
    @DisplayName("Listar exemplares de um item pelo código montado em tempo de execução")
    void listarExemplaresComCodigoMontado() throws BibliotecaException {
        assertEquals(1, biblioteca.acervo().listarExemplares(copia("L1")).size());
    }

    @Test
    @DisplayName("Código de item repetido é detectado mesmo vindo de outro objeto String")
    void codigoRepetidoComTextoMontado() {
        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.acervo().cadastrarItem(copia("L1"), "Outro", "X", "Jogo", 2000));
    }

    @Test
    @DisplayName("Tombo repetido é detectado mesmo vindo de outro objeto String")
    void tomboRepetidoComTextoMontado() {
        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.acervo().adicionarExemplar("L1", copia("T-1")));
    }

    @Test
    @DisplayName("Matrícula repetida é detectada mesmo vinda de outro objeto String")
    void matriculaRepetidaComTextoMontado() {
        assertThrows(RecursoDuplicadoException.class, () ->
                biblioteca.usuarios().cadastrarUsuario(copia("2026001"), "Outra Ana"));
    }

    @Test
    @DisplayName("Emprestar e devolver com tombo e matrícula montados em tempo de execução")
    void emprestarEDevolverComTextoMontado() throws BibliotecaException {
        biblioteca.emprestimos().emprestar(copia("T-1"), copia("2026001"), DIA);

        assertEquals(1, biblioteca.emprestimos()
                .listarEmprestimosDoUsuario(copia("2026001")).size());
        assertEquals(StatusExemplar.EMPRESTADO,
                biblioteca.acervo().listarExemplares("L1").get(0).status());

        biblioteca.emprestimos().devolver(copia("T-1"), DIA.plusDays(1));

        assertEquals(StatusExemplar.DISPONIVEL,
                biblioteca.acervo().listarExemplares("L1").get(0).status());
    }

    @Test
    @DisplayName("Baixar exemplar e desativar usuário com texto montado em tempo de execução")
    void baixarEDesativarComTextoMontado() throws BibliotecaException {
        biblioteca.acervo().baixarExemplar(copia("T-1"));
        biblioteca.usuarios().desativarUsuario(copia("2026001"));

        assertEquals(StatusExemplar.INDISPONIVEL,
                biblioteca.acervo().listarExemplares("L1").get(0).status());
        assertTrue(!biblioteca.usuarios().buscarUsuario("2026001").ativo());
    }
}