package br.ufpb.dcx.poo.biblioteca.jogos;


import br.ufpb.dcx.poo.biblioteca.contrato.AcervoService;
import br.ufpb.dcx.poo.biblioteca.contrato.ExemplarView;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.OperacaoNaoPermitidaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoDuplicadoException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;



import java.util.ArrayList;
import java.util.List;



public class AcervoDeJogos implements AcervoService {

    private final List<Jogo> jogos = new ArrayList<>();


    @Override
    public void cadastrarItem(String codigo, String titulo, String autoria,
                              String categoria, int ano)
            throws RecursoDuplicadoException {

        exigirTextoPreenchido(codigo, "codigo");
        exigirTextoPreenchido(titulo, "titulo");

        if (ano > java.time.Year.now().getValue()) {
            throw new DadosInvalidosException(
                    "O ano de lançamento não pode ser futuro."
            );
        }

        if (localizar(codigo) != null) {
            throw new RecursoDuplicadoException("Já existe item com o código " + codigo);
        }
        jogos.add(new Jogo(codigo, titulo, autoria, categoria, ano));
    }

    @Override
    public ItemView buscarItem(String codigo) throws RecursoNaoEncontradoException {
        for (Jogo jogo : jogos) {
            if (jogo.getCodigo().equals(codigo)) {

                return paraView(jogo);
            }
        }

        throw new RecursoNaoEncontradoException(
                "Item não encontrado: " + codigo
        );
    }

    @Override
    public List<ItemView> listarItens() {
        List<ItemView> resultado = new ArrayList<>();
        for (Jogo jogo : jogos) {
            resultado.add(paraView(jogo));
        }
        resultado.sort((a, b) -> a.titulo().compareToIgnoreCase(b.titulo()));
        return resultado;
    }

    @Override
    public List<ItemView> buscarPorTitulo(String trecho) {
        return jogos.stream()
                .filter(jogo -> jogo.getTitulo()
                        .toLowerCase()
                        .contains(trecho.toLowerCase()))
                .map(jogo -> {
                    int total = jogo.getExemplares().size();

                    int disponiveis = (int) jogo.getExemplares().stream()
                            .filter(exemplar -> exemplar.getStatus() == StatusExemplar.DISPONIVEL)
                            .count();

                    return new ItemView(
                            jogo.getCodigo(),
                            jogo.getTitulo(),
                            jogo.getAutoria(),
                            jogo.getCategoria(),
                            jogo.getAno(),
                            total,
                            disponiveis
                    );
                })
                .toList();

    }

    @Override
    public List<ItemView> buscarPorCategoria(String categoria) {exigirTextoPreenchido(categoria, "categoria");

        return jogos.stream()
                .filter(jogo -> jogo.getCategoria()
                        .equalsIgnoreCase(categoria.trim()))
                .sorted((a, b) -> a.getTitulo()
                        .compareToIgnoreCase(b.getTitulo()))
                .map(this::paraView)
                .toList();
    }

    @Override
    public void adicionarExemplar(String codigoDoItem, String tombo) throws RecursoNaoEncontradoException, RecursoDuplicadoException {
        Jogo jogo = localizar(codigoDoItem);
        if (tombo == null || tombo.isBlank()) {
            throw new DadosInvalidosException(
                    "O tombo do exemplar é obrigatório.");
        }

        if (jogo == null) {
            throw new RecursoNaoEncontradoException(
                    "Item não encontrado: " + codigoDoItem
            );
        }

        for (Jogo item : jogos) {
            for (Exemplar exemplar : item.getExemplares()) {
                if (exemplar.getTombo().equals(tombo)) {
                    throw new RecursoDuplicadoException(
                            "Já existe exemplar com o tombo " + tombo
                    );
                }
            }
        }

        Exemplar exemplar = new Exemplar(tombo, jogo);
        jogo.getExemplares().add(exemplar);

    }

    @Override
    public List<ExemplarView> listarExemplares(String codigoDoItem) throws RecursoNaoEncontradoException {
        Jogo jogo = localizar(codigoDoItem);

        if (jogo == null) {
            throw new RecursoNaoEncontradoException(
                    "Item não encontrado: " + codigoDoItem
            );
        }

        List<ExemplarView> resultado = new ArrayList<>();

        for (Exemplar exemplar : jogo.getExemplares()) {
            resultado.add(new ExemplarView(
                    exemplar.getTombo(),
                    jogo.getCodigo(),
                    exemplar.getStatus()
            ));
        }

        return resultado;
    }

    /** Devolve o exemplar ou null se o tombo não existir. */
    Exemplar localizarExemplar(String tombo) {
        for (Jogo jogo : jogos) {
            for (Exemplar exemplar : jogo.getExemplares()) {
                if (exemplar.getTombo().equals(tombo)) {
                    return exemplar;
                }
            }
        }
        return null;
    }

    @Override
    public void baixarExemplar(String tombo) throws RecursoNaoEncontradoException, OperacaoNaoPermitidaException {
        exigirTextoPreenchido(tombo, "tombo");
        Exemplar exemplar = localizarExemplar(tombo);

        if (exemplar == null) {
            throw new RecursoNaoEncontradoException(
                    "Exemplar não encontrado: " + tombo
            );
        }

        if (exemplar.getStatus() == StatusExemplar.INDISPONIVEL) {
            throw new OperacaoNaoPermitidaException(
                    "Exemplar já está baixado."
            );
        }

        if (exemplar.getStatus() == StatusExemplar.EMPRESTADO) {
            throw new OperacaoNaoPermitidaException(
                    "Não é possível baixar um exemplar emprestado."
            );
        }

        // Um exemplar RESERVADO pode ser baixado: a reserva volta a esperar.
        Reserva reserva = exemplar.getReservaDona();
        if (reserva != null) {
            reserva.liberarExemplar();
        }

        exemplar.setStatus(StatusExemplar.INDISPONIVEL);
    }

    private Jogo localizar(String codigo) {
        for (Jogo item : jogos) {
            if (item.getCodigo().equals(codigo)) {
                return item;
            }
        }
        return null;
    }
    private ItemView paraView(Jogo jogo) {
        int disponiveis = 0;
        for (br.ufpb.dcx.poo.biblioteca.jogos.Exemplar exemplar : jogo.getExemplares()) {
            if (exemplar.getStatus() == StatusExemplar.DISPONIVEL) {
                disponiveis++;
            }
        }
        return new ItemView(
                jogo.getCodigo(),
                jogo.getTitulo(),
                jogo.getAutoria(),
                jogo.getCategoria(),
                jogo.getAno(),
                jogo.getExemplares().size(),
                disponiveis);
    }

    private static void exigirTextoPreenchido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException("O campo " + campo + " é obrigatório.");
        }
    }

    public void definirClassificacaoIndicativa(String codigo, int classificacao)
            throws RecursoNaoEncontradoException {
        exigirTextoPreenchido(codigo, "codigo");

        Jogo jogo = localizar(codigo);

        if (jogo == null) {
            throw new RecursoNaoEncontradoException(
                    "Item não encontrado: " + codigo);
        }

        jogo.definirClassificacaoIndicativa(classificacao);
    }

    List<Jogo> itens() {
        return jogos;
    }

    void limpar() {
        jogos.clear();
    }

    void restaurarJogo(String codigo, String titulo,
                       String autoria, String categoria,
                       int ano, int classificacao) {

        exigirTextoPreenchido(codigo, "codigo");
        exigirTextoPreenchido(titulo, "titulo");

        if (localizar(codigo) != null) {
            throw new DadosInvalidosException(
                    "Jogo repetido no arquivo: " + codigo);
        }

        Jogo jogo = new Jogo(codigo, titulo, autoria, categoria, ano);

        jogo.definirClassificacaoIndicativa(classificacao);

        jogos.add(jogo);
    }

    void restaurarExemplar(String codigo, String tombo,
                           StatusExemplar status) {

        exigirTextoPreenchido(tombo, "tombo");

        Jogo jogo = localizar(codigo);

        if (jogo == null) {
            throw new DadosInvalidosException(
                    "Jogo não encontrado para o exemplar: " + codigo);
        }

        if (localizarExemplar(tombo) != null) {
            throw new DadosInvalidosException(
                    "Tombo repetido no arquivo: " + tombo);
        }

        Exemplar exemplar = new Exemplar(tombo, jogo);
        exemplar.setStatus(status);

        jogo.getExemplares().add(exemplar);
    }


}