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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;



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

        if (localizarJogo(codigo) != null) {
            throw new RecursoDuplicadoException("Já existe item com o código " + codigo);
        }
        jogos.add(new Jogo(codigo, titulo, autoria, categoria, ano));
    }

    @Override
    public ItemView buscarItem(String codigo) throws RecursoNaoEncontradoException {
        return paraView(exigirJogo(codigo));
    }

    @Override
    public List<ItemView> listarItens() {
        return buscar(jogo -> true);
    }

    @Override
    public List<ItemView> buscarPorTitulo(String trecho) {
        if (trecho == null) {
            throw new DadosInvalidosException(
                    "O trecho do título é obrigatório.");
        }

        String procurado = trecho.toLowerCase(Locale.ROOT);

        return buscar(jogo -> jogo.getTitulo()
                .toLowerCase(Locale.ROOT)
                .contains(procurado));
    }

    @Override
    public List<ItemView> buscarPorCategoria(String categoria) {
        exigirTextoPreenchido(categoria, "categoria");

        String procurada = categoria.trim();

        // procurada.equalsIgnoreCase(null) é false: item sem categoria não casa
        return buscar(jogo -> procurada.equalsIgnoreCase(jogo.getCategoria()));
    }

    /** Itens que atendem ao critério, ordenados por título sem diferenciar maiúsculas. */
    private List<ItemView> buscar(Predicate<Jogo> criterio) {
        return jogos.stream()
                .filter(criterio)
                .sorted(Comparator.comparing(
                        Jogo::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .map(this::paraView)
                .toList();
    }

    @Override
    public void adicionarExemplar(String codigoDoItem, String tombo) throws RecursoNaoEncontradoException, RecursoDuplicadoException {
        if (tombo == null || tombo.isBlank()) {
            throw new DadosInvalidosException(
                    "O tombo do exemplar é obrigatório.");
        }

        Jogo jogo = exigirJogo(codigoDoItem);

        if (localizarExemplar(tombo) != null) {
            throw new RecursoDuplicadoException(
                    "Já existe exemplar com o tombo " + tombo
            );
        }

        jogo.adicionarExemplar(tombo);
    }

    @Override
    public List<ExemplarView> listarExemplares(String codigoDoItem) throws RecursoNaoEncontradoException {
        Jogo jogo = exigirJogo(codigoDoItem);

        List<ExemplarView> resultado = new ArrayList<>();

        for (Exemplar exemplar : jogo.getExemplares()) {
            resultado.add(new ExemplarView(
                    exemplar.getTombo(),
                    jogo.getCodigo(),
                    exemplar.getStatus()
            ));
        }
        resultado.sort(Comparator.comparing(ExemplarView::tombo));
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
        Exemplar exemplar = exigirExemplar(tombo);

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

    /** Devolve o jogo ou null se o código não existir. */
    Jogo localizarJogo(String codigo) {
        for (Jogo item : jogos) {
            if (item.getCodigo().equals(codigo)) {
                return item;
            }
        }
        return null;
    }

    /** Único lugar que transforma "não achei o jogo" em exceção. */
    Jogo exigirJogo(String codigo) throws RecursoNaoEncontradoException {
        Jogo jogo = localizarJogo(codigo);

        if (jogo == null) {
            throw new RecursoNaoEncontradoException(
                    "Item não encontrado: " + codigo);
        }
        return jogo;
    }

    /** Único lugar que transforma "não achei o exemplar" em exceção. */
    Exemplar exigirExemplar(String tombo) throws RecursoNaoEncontradoException {
        Exemplar exemplar = localizarExemplar(tombo);

        if (exemplar == null) {
            throw new RecursoNaoEncontradoException(
                    "Exemplar não encontrado: " + tombo);
        }
        return exemplar;
    }

    ItemView paraView(Jogo jogo) {
        return new ItemView(
                jogo.getCodigo(),
                jogo.getTitulo(),
                jogo.getAutoria(),
                jogo.getCategoria(),
                jogo.getAno(),
                jogo.getExemplares().size(),
                jogo.exemplaresDisponiveis());
    }

    private static void exigirTextoPreenchido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException("O campo " + campo + " é obrigatório.");
        }
    }

    public void definirClassificacaoIndicativa(String codigo, int classificacao)
            throws RecursoNaoEncontradoException {
        exigirTextoPreenchido(codigo, "codigo");

        exigirJogo(codigo).definirClassificacaoIndicativa(classificacao);
    }

    /** Visão somente leitura: quem quiser incluir usa cadastrarItem. */
    List<Jogo> itens() {
        return Collections.unmodifiableList(jogos);
    }

    void restaurarJogo(String codigo, String titulo,
                       String autoria, String categoria,
                       int ano, int classificacao) {

        exigirTextoPreenchido(codigo, "codigo");
        exigirTextoPreenchido(titulo, "titulo");

        if (localizarJogo(codigo) != null) {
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

        Jogo jogo = localizarJogo(codigo);

        if (jogo == null) {
            throw new DadosInvalidosException(
                    "Jogo não encontrado para o exemplar: " + codigo);
        }

        if (localizarExemplar(tombo) != null) {
            throw new DadosInvalidosException(
                    "Tombo repetido no arquivo: " + tombo);
        }

        jogo.adicionarExemplar(tombo).setStatus(status);
    }


}