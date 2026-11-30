package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;
import br.ufpb.dcx.poo.biblioteca.persistencia.ArquivoDeTabela;

import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static br.ufpb.dcx.poo.biblioteca.persistencia.CampoDeTexto.codificar;
import static br.ufpb.dcx.poo.biblioteca.persistencia.CampoDeTexto.decodificar;
import static br.ufpb.dcx.poo.biblioteca.persistencia.ErrosDePersistencia.falha;

/**
 * Converte o estado do domínio em registros de arquivo e vice-versa.
 * Não faz E/S: quem lê e grava linhas é o ArquivoDeTabela.
 */
class RepositorioEmArquivos {

    /** Data de devolução ou exemplar separado ausentes. */
    private static final String AUSENTE = "-";

    private final ArquivoDeTabela arquivoDeJogos;
    private final ArquivoDeTabela arquivoDeExemplares;
    private final ArquivoDeTabela arquivoDeUsuarios;
    private final ArquivoDeTabela arquivoDeEmprestimos;
    private final ArquivoDeTabela arquivoDeReservas;

    RepositorioEmArquivos(Path pasta) {
        arquivoDeJogos = new ArquivoDeTabela(pasta, "jogos.txt", 6);
        arquivoDeExemplares = new ArquivoDeTabela(pasta, "exemplares.txt", 3);
        arquivoDeUsuarios = new ArquivoDeTabela(pasta, "usuarios.txt", 4);
        arquivoDeEmprestimos = new ArquivoDeTabela(pasta, "emprestimos.txt", 5);
        arquivoDeReservas = new ArquivoDeTabela(pasta, "reservas.txt", 5);
    }

    // ------------------------------------------------------------------
    // Salvar
    // ------------------------------------------------------------------

    void salvar(AcervoDeJogos acervo, DadosdoUsuario usuarios,
                EmprestimosDeJogos emprestimos) throws PersistenciaException {

        List<ArquivoDeTabela> todos = List.of(
                arquivoDeJogos, arquivoDeExemplares, arquivoDeUsuarios,
                arquivoDeEmprestimos, arquivoDeReservas);

        try {
            arquivoDeJogos.gravarTemporario(registrosDeJogos(acervo));
            arquivoDeExemplares.gravarTemporario(registrosDeExemplares(acervo));
            arquivoDeUsuarios.gravarTemporario(registrosDeUsuarios(usuarios));
            arquivoDeEmprestimos.gravarTemporario(
                    registrosDeEmprestimos(emprestimos));
            arquivoDeReservas.gravarTemporario(
                    registrosDeReservas(emprestimos));
        } catch (PersistenciaException e) {
            todos.forEach(ArquivoDeTabela::descartarTemporario);
            throw e;
        }

        for (ArquivoDeTabela arquivo : todos) {
            arquivo.publicar();
        }
    }

    private List<String[]> registrosDeJogos(AcervoDeJogos acervo) {
        return acervo.itens().stream()
                .map(jogo -> new String[] {
                        codificar(jogo.getCodigo()),
                        codificar(jogo.getTitulo()),
                        codificar(jogo.getAutoria()),
                        codificar(jogo.getCategoria()),
                        String.valueOf(jogo.getAno()),
                        String.valueOf(jogo.getClassificacaoIndicativa())})
                .toList();
    }

    private List<String[]> registrosDeExemplares(AcervoDeJogos acervo) {
        return acervo.itens().stream()
                .flatMap(jogo -> jogo.getExemplares().stream())
                .map(exemplar -> new String[] {
                        codificar(exemplar.getItem().getCodigo()),
                        codificar(exemplar.getTombo()),
                        exemplar.getStatus().name()})
                .toList();
    }

    private List<String[]> registrosDeUsuarios(DadosdoUsuario usuarios) {
        return usuarios.listarTodosUsuarios().stream()
                .sorted(Comparator.comparing(Usuario::getMatricula))
                .map(usuario -> new String[] {
                        codificar(usuario.getMatricula()),
                        codificar(usuario.getNome()),
                        String.valueOf(usuario.getIdade()),
                        String.valueOf(usuario.isAtivo())})
                .toList();
    }

    private List<String[]> registrosDeEmprestimos(
            EmprestimosDeJogos emprestimos) {
        return emprestimos.listarTodosEmprestimos().stream()
                .map(emprestimo -> new String[] {
                        codificar(emprestimo.getId()),
                        codificar(emprestimo.getExemplar().getTombo()),
                        codificar(emprestimo.getUsuario().getMatricula()),
                        emprestimo.getDataDoEmprestimo().toString(),
                        emprestimo.estaAtivo()
                                ? AUSENTE
                                : emprestimo.getDataDaDevolucao().toString()})
                .toList();
    }

    /** A posição na fila é a ordem das linhas de cada jogo. */
    private List<String[]> registrosDeReservas(EmprestimosDeJogos emprestimos) {
        return emprestimos.listarTodasReservas().stream()
                .map(reserva -> new String[] {
                        codificar(reserva.getId()),
                        codificar(reserva.getJogo().getCodigo()),
                        codificar(reserva.getUsuario().getMatricula()),
                        reserva.getData().toString(),
                        reserva.temExemplarSeparado()
                                ? codificar(reserva.getExemplarSeparado()
                                            .getTombo())
                                : AUSENTE})
                .toList();
    }

    // ------------------------------------------------------------------
    // Carregar
    // ------------------------------------------------------------------

    /**
     * Carrega nos objetos recebidos, que devem ser novos e vazios. Quem chama
     * só os adota se nenhuma exceção for lançada. A ordem importa: cada
     * arquivo referencia o anterior por código, tombo ou matrícula.
     */
    void carregar(AcervoDeJogos acervo, DadosdoUsuario usuarios,
                  EmprestimosDeJogos emprestimos) throws PersistenciaException {

        carregarTabela(arquivoDeJogos, c -> acervo.restaurarJogo(
                decodificar(c[0]), decodificar(c[1]),
                decodificar(c[2]), decodificar(c[3]),
                Integer.parseInt(c[4]), Integer.parseInt(c[5])));

        carregarTabela(arquivoDeExemplares, c -> acervo.restaurarExemplar(
                decodificar(c[0]), decodificar(c[1]),
                StatusExemplar.valueOf(c[2])));

        carregarTabela(arquivoDeUsuarios, c -> usuarios.restaurarUsuario(
                decodificar(c[0]), decodificar(c[1]),
                Integer.parseInt(c[2]), lerBooleano(c[3])));

        carregarTabela(arquivoDeEmprestimos, c -> emprestimos.restaurarEmprestimo(
                decodificar(c[0]), decodificar(c[1]), decodificar(c[2]),
                LocalDate.parse(c[3]),
                c[4].equals(AUSENTE) ? null : LocalDate.parse(c[4])));

        carregarTabela(arquivoDeReservas, c -> emprestimos.restaurarReserva(
                decodificar(c[0]), decodificar(c[1]), decodificar(c[2]),
                LocalDate.parse(c[3]),
                c[4].equals(AUSENTE) ? null : decodificar(c[4])));

        verificarConsistencia(acervo, emprestimos);
    }

    @FunctionalInterface
    private interface Restaurador {
        void restaurar(String[] campos)
                throws PersistenciaException, RecursoNaoEncontradoException;
    }

    private void carregarTabela(ArquivoDeTabela tabela, Restaurador restaurador)
            throws PersistenciaException {

        int numero = 0;

        for (String[] campos : tabela.ler()) {
            numero++;
            try {
                restaurador.restaurar(campos);
            } catch (IllegalArgumentException | DateTimeException
                     | RecursoNaoEncontradoException e) {
                // IllegalArgumentException cobre NumberFormatException,
                // valueOf de enum e DadosInvalidosException.
                throw falha("Registro inválido na linha " + numero
                        + " de " + tabela.nome(), e);
            }
        }
    }

    private static boolean lerBooleano(String texto) {
        if (texto.equals("true")) {
            return true;
        }
        if (texto.equals("false")) {
            return false;
        }
        throw new IllegalArgumentException("Booleano inválido: " + texto);
    }

    /** Estados que nenhuma operação do sistema produziria. */
    private void verificarConsistencia(AcervoDeJogos acervo,
                                       EmprestimosDeJogos emprestimos)
            throws PersistenciaException {

        Set<String> comEmprestimoAtivo = emprestimos.listarTodosEmprestimos()
                .stream()
                .filter(Emprestimo::estaAtivo)
                .map(emprestimo -> emprestimo.getExemplar().getTombo())
                .collect(Collectors.toSet());

        for (Jogo jogo : acervo.itens()) {
            for (Exemplar exemplar : jogo.getExemplares()) {

                if (exemplar.getStatus() == StatusExemplar.EMPRESTADO
                        && !comEmprestimoAtivo.contains(exemplar.getTombo())) {
                    throw new PersistenciaException(
                            "Exemplar " + exemplar.getTombo()
                                    + " está EMPRESTADO sem empréstimo ativo.");
                }

                if (exemplar.getStatus() == StatusExemplar.RESERVADO
                        && exemplar.getReservaDona() == null) {
                    throw new PersistenciaException(
                            "Exemplar " + exemplar.getTombo()
                                    + " está RESERVADO sem reserva.");
                }
            }
        }
    }
}
