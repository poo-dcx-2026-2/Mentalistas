package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.ExemplarIndisponivelException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Persistência pelo contrato: ida e volta, arquivo ausente e corrompido. */
class PersistenciaDaBibliotecaTest {

    private static final LocalDate SEGUNDA = LocalDate.of(2026, 11, 2);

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

    /**
     * Estado com de tudo: texto com ";" e acento, autoria e categoria nulas,
     * exemplar baixado, empréstimo devolvido e ativo, usuário inativo e uma
     * fila onde o primeiro já tem exemplar separado (T-3 RESERVADO).
     */
    private Biblioteca montarBibliotecaCompleta() throws BibliotecaException {
        Biblioteca b = Fabrica.novaBiblioteca();

        b.acervo().cadastrarItem("L1", "Carcassonne; edição ação", "Wrede", "Jogo", 2000);
        b.acervo().cadastrarItem("L2", "Catan", "Teuber", "Estratégia", 1995);
        b.acervo().cadastrarItem("L3", "Sem autoria", null, null, 2010);
        b.acervo().adicionarExemplar("L1", "T-1");
        b.acervo().adicionarExemplar("L1", "T-2");
        b.acervo().adicionarExemplar("L1", "T-4");
        b.acervo().adicionarExemplar("L2", "T-3");
        b.acervo().baixarExemplar("T-4");

        b.usuarios().cadastrarUsuario("1", "Ana");
        b.usuarios().cadastrarUsuario("2", "Bruno");
        b.usuarios().cadastrarUsuario("3", "Carla");

        b.emprestimos().emprestar("T-1", "1", SEGUNDA);
        b.emprestimos().devolver("T-1", SEGUNDA.plusDays(1));
        b.emprestimos().emprestar("T-2", "1", SEGUNDA);
        b.emprestimos().emprestar("T-3", "1", SEGUNDA);
        b.emprestimos().reservar("L2", "2", SEGUNDA);
        b.emprestimos().reservar("L2", "3", SEGUNDA.plusDays(1));
        b.emprestimos().devolver("T-3", SEGUNDA.plusDays(2));
        b.usuarios().desativarUsuario("3");

        return b;
    }

    private void conferirIguais(Biblioteca esperada, Biblioteca obtida)
            throws BibliotecaException {

        assertEquals(esperada.acervo().listarItens(),
                obtida.acervo().listarItens());

        for (ItemView item : esperada.acervo().listarItens()) {
            assertEquals(esperada.acervo().listarExemplares(item.codigo()),
                    obtida.acervo().listarExemplares(item.codigo()));
            assertEquals(esperada.emprestimos().listarReservas(item.codigo()),
                    obtida.emprestimos().listarReservas(item.codigo()));
        }

        assertEquals(esperada.usuarios().listarUsuarios(),
                obtida.usuarios().listarUsuarios());

        for (String matricula : List.of("1", "2", "3")) {
            assertEquals(
                    esperada.emprestimos().listarEmprestimosDoUsuario(matricula),
                    obtida.emprestimos().listarEmprestimosDoUsuario(matricula));
        }

        assertEquals(
                esperada.emprestimos().listarAtrasados(SEGUNDA.plusDays(30)),
                obtida.emprestimos().listarAtrasados(SEGUNDA.plusDays(30)));
    }

    private static String linha(String... campos) {
        return String.join(";", campos);
    }

    private void sobrescrever(String arquivo, String conteudo) throws IOException {
        Files.writeString(pasta.resolve(arquivo), conteudo);
    }

    /** Salva um estado válido, corrompe um arquivo e tenta carregar. */
    private PersistenciaException carregarCorrompido(String arquivo, String conteudo)
            throws BibliotecaException, IOException {

        montarBibliotecaCompleta().salvar();
        sobrescrever(arquivo, conteudo);

        Biblioteca alvo = Fabrica.novaBiblioteca();
        alvo.acervo().cadastrarItem("X", "Já estava na memória", "Autor", "jogo", 2020);

        PersistenciaException erro = assertThrows(PersistenciaException.class,
                alvo::carregar);

        assertEquals(1, alvo.acervo().listarItens().size());
        assertEquals("X", alvo.acervo().listarItens().get(0).codigo());
        return erro;
    }

    // ---------------- ida e volta ----------------

    @Test
    @DisplayName("todo o estado salvo volta igual numa biblioteca nova")
    void estadoCompletoVoltaIgual() throws BibliotecaException {
        Biblioteca original = montarBibliotecaCompleta();
        original.salvar();

        Biblioteca recarregada = Fabrica.novaBiblioteca();
        recarregada.carregar();

        conferirIguais(original, recarregada);
    }

    @Test
    @DisplayName("texto com ponto e vírgula, acento e valores nulos volta igual")
    void textoEspecialENulosVoltam() throws BibliotecaException {
        Biblioteca original = montarBibliotecaCompleta();
        original.salvar();

        Biblioteca recarregada = Fabrica.novaBiblioteca();
        recarregada.carregar();

        ItemView carcassonne = recarregada.acervo().buscarItem("L1");
        ItemView semAutoria = recarregada.acervo().buscarItem("L3");

        assertEquals("Carcassonne; edição ação", carcassonne.titulo());
        assertNull(semAutoria.autoria());
        assertNull(semAutoria.categoria());
    }

    @Test
    @DisplayName("ids novos continuam únicos depois de carregar")
    void idsNovosNaoRepetemOsCarregados() throws BibliotecaException {
        Biblioteca original = montarBibliotecaCompleta();
        original.salvar();
        Biblioteca recarregada = Fabrica.novaBiblioteca();
        recarregada.carregar();

        List<String> idsExistentes = new ArrayList<>();
        for (String matricula : List.of("1", "2", "3")) {
            recarregada.emprestimos().listarEmprestimosDoUsuario(matricula)
                    .forEach(e -> idsExistentes.add(e.id()));
        }
        recarregada.emprestimos().listarReservas("L2")
                .forEach(r -> idsExistentes.add(r.id()));

        String novo = recarregada.emprestimos().emprestar("T-1", "2", SEGUNDA.plusDays(5));

        assertFalse(idsExistentes.contains(novo));
    }

    @Test
    @DisplayName("a reserva com exemplar separado continua valendo depois de carregar")
    void reservaSeparadaSobreviveAoCarregar() throws BibliotecaException {
        montarBibliotecaCompleta().salvar();
        Biblioteca recarregada = Fabrica.novaBiblioteca();
        recarregada.carregar();

        assertEquals(StatusExemplar.RESERVADO,
                recarregada.acervo().listarExemplares("L2").get(0).status());

        assertThrows(ExemplarIndisponivelException.class,
                () -> recarregada.emprestimos().emprestar("T-3", "1", SEGUNDA.plusDays(5)));

        assertDoesNotThrow(
                () -> recarregada.emprestimos().emprestar("T-3", "2", SEGUNDA.plusDays(5)));
        assertEquals(1, recarregada.emprestimos().listarReservas("L2").size());
    }

    // ---------------- ausência de dados ----------------

    @Test
    @DisplayName("diretório ausente equivale a estado vazio e substitui a memória")
    void diretorioAusenteEquivaleAEstadoVazio() throws BibliotecaException {
        System.setProperty("biblioteca.dados", pasta.resolve("nao-existe").toString());

        Biblioteca b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("X", "Em memória", "Autor", "jogo", 2020);

        b.carregar();

        assertTrue(b.acervo().listarItens().isEmpty());
        assertTrue(b.usuarios().listarUsuarios().isEmpty());
    }

    @Test
    @DisplayName("pasta existente sem arquivos equivale a estado vazio")
    void pastaSemArquivosEquivaleAEstadoVazio() throws BibliotecaException {
        Biblioteca b = Fabrica.novaBiblioteca();

        assertDoesNotThrow(b::carregar);

        assertTrue(b.acervo().listarItens().isEmpty());
    }

    @Test
    @DisplayName("a fábrica não carrega nada do disco sozinha")
    void fabricaNaoCarregaDoDisco() throws BibliotecaException {
        montarBibliotecaCompleta().salvar();

        Biblioteca nova = Fabrica.novaBiblioteca();

        assertTrue(nova.acervo().listarItens().isEmpty());
    }

    @Test
    @DisplayName("a propriedade biblioteca.dados é lida no momento de salvar")
    void propriedadeEhLidaNaChamada() throws BibliotecaException {
        Biblioteca b = montarBibliotecaCompleta();
        Path outra = pasta.resolve("outra");
        System.setProperty("biblioteca.dados", outra.toString());

        b.salvar();

        assertTrue(Files.exists(outra.resolve("jogos.txt")));
    }

    @Test
    @DisplayName("salvar não deixa arquivos temporários para trás")
    void salvarNaoDeixaTemporarios() throws BibliotecaException, IOException {
        montarBibliotecaCompleta().salvar();

        try (Stream<Path> arquivos = Files.list(pasta)) {
            assertTrue(arquivos.noneMatch(a -> a.toString().endsWith(".tmp")));
        }
    }

    @Test
    @DisplayName("falha de escrita vira PersistenciaException com a causa preservada")
    void falhaDeEscritaPreservaACausa() throws BibliotecaException, IOException {
        Path umArquivo = Files.writeString(pasta.resolve("arquivo"), "x");
        System.setProperty("biblioteca.dados", umArquivo.resolve("dados").toString());

        Biblioteca b = Fabrica.novaBiblioteca();
        PersistenciaException erro = assertThrows(PersistenciaException.class, b::salvar);

        assertTrue(erro.getCause() instanceof IOException);
    }

    // ---------------- arquivo corrompido ----------------

    @Test
    @DisplayName("linha com campos a menos em jogos.txt")
    void linhaMalFormada() throws Exception {
        PersistenciaException erro =
                carregarCorrompido("jogos.txt", "so-um-campo\n");

        assertTrue(erro.getMessage().contains("mal formada"));
    }

    @Test
    @DisplayName("ano que não é número preserva NumberFormatException como causa")
    void anoInvalido() throws Exception {
        PersistenciaException erro = carregarCorrompido("jogos.txt",
                linha("TDE=", "VGl0dWxv", "QQ==", "QQ==", "dois mil", "0") + "\n");

        assertTrue(erro.getCause() instanceof NumberFormatException);
    }

    @Test
    @DisplayName("texto que não é Base64 válido")
    void base64Invalido() throws Exception {
        carregarCorrompido("jogos.txt",
                linha("%%%", "VGl0dWxv", "QQ==", "QQ==", "2000", "0") + "\n");
    }

    @Test
    @DisplayName("classificação indicativa inválida")
    void classificacaoInvalida() throws Exception {
        carregarCorrompido("jogos.txt",
                linha("TDE=", "VGl0dWxv", "QQ==", "QQ==", "2000", "15") + "\n");
    }

    @Test
    @DisplayName("status de exemplar desconhecido")
    void statusDesconhecido() throws Exception {
        carregarCorrompido("exemplares.txt",
                linha("TDE=", "VC05", "QUEBRADO") + "\n");
    }

    @Test
    @DisplayName("exemplar de jogo inexistente")
    void exemplarDeJogoInexistente() throws Exception {
        // L99 / T-9 em Base64
        carregarCorrompido("exemplares.txt",
                linha("TDk5", "VC05", "DISPONIVEL") + "\n");
    }

    @Test
    @DisplayName("empréstimo de tombo inexistente")
    void emprestimoComTomboInexistente() throws Exception {
        // id "e1", tombo "T-99", matrícula "1"
        carregarCorrompido("emprestimos.txt",
                linha("ZTE=", "VC05OQ==", "MQ==", "2026-11-02", "-") + "\n");
    }

    @Test
    @DisplayName("data de empréstimo inválida")
    void dataInvalida() throws Exception {
        carregarCorrompido("emprestimos.txt",
                linha("ZTE=", "VC0y", "MQ==", "2026-13-45", "-") + "\n");
    }

    @Test
    @DisplayName("reserva com exemplar separado inexistente")
    void reservaComExemplarSeparadoInexistente() throws Exception {
        // id "r1", jogo "L2", matrícula "2", tombo "T-99"
        carregarCorrompido("reservas.txt",
                linha("cjE=", "TDI=", "Mg==", "2026-11-02", "VC05OQ==") + "\n");
    }

    @Test
    @DisplayName("exemplar RESERVADO sem nenhuma reserva que o reivindique")
    void reservadoSemReserva() throws Exception {
        carregarCorrompido("reservas.txt", "");
    }

    @Test
    @DisplayName("exemplar EMPRESTADO sem empréstimo ativo")
    void emprestadoSemEmprestimo() throws Exception {
        carregarCorrompido("emprestimos.txt", "");
    }

    @Test
    @DisplayName("jogo repetido no arquivo")
    void jogoRepetido() throws Exception {
        String umJogo = linha("TDE=", "VGl0dWxv", "QQ==", "QQ==", "2000", "0");
        PersistenciaException erro = carregarCorrompido(
                "jogos.txt", umJogo + "\n" + umJogo + "\n");

        assertTrue(erro.getCause().getMessage().contains("repetido"));
    }
}
