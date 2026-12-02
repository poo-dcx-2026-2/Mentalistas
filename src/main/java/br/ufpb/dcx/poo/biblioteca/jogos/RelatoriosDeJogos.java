package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Relatórios de leitura. Nenhum altera item, exemplar, usuário, empréstimo
 * ou reserva: cada um só lê o estado e devolve o resultado da operação
 * terminal do pipeline.
 *
 * <p>Esta instância enxerga os serviços que a Locadora tinha ao criá-la.
 * Como carregar() troca esses serviços, quem precisa do estado carregado
 * deve pedir biblioteca.relatorios() depois de carregar.</p>
 */
public class RelatoriosDeJogos implements RelatorioService {

    /** Mais empréstimos primeiro; empate pelo título (sem diferenciar maiúsculas) e depois pelo código. */
    private static final Comparator<Map.Entry<Jogo, Long>> MAIS_EMPRESTADOS_PRIMEIRO =
            Map.Entry.<Jogo, Long>comparingByValue().reversed()
                    .thenComparing(entrada -> entrada.getKey().getTitulo(),
                            String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(entrada -> entrada.getKey().getCodigo());

    private final AcervoDeJogos acervo;
    private final DadosdoUsuario usuarios;
    private final EmprestimosDeJogos emprestimos;

    public RelatoriosDeJogos(AcervoDeJogos acervo,
                             DadosdoUsuario usuarios,
                             EmprestimosDeJogos emprestimos) {
        this.acervo = acervo;
        this.usuarios = usuarios;
        this.emprestimos = emprestimos;
    }

    @Override
    public Map<String, Long> emprestimosPorCategoria() {
        return emprestimos.listarTodosEmprestimos().stream()
                .map(emprestimo -> emprestimo.getExemplar().getItem().getCategoria())
                .filter(Objects::nonNull)
                .map(categoria -> categoria.toLowerCase(Locale.ROOT))
                .collect(Collectors.groupingBy(
                        Function.identity(), TreeMap::new, Collectors.counting()));
    }

    @Override
    public double taxaDeOcupacaoDoAcervo() {
        long emCirculacao = exemplares()
                .filter(exemplar -> exemplar.getStatus() != StatusExemplar.INDISPONIVEL)
                .count();

        if (emCirculacao == 0) {
            return 0.0;
        }

        long emprestados = exemplares()
                .filter(exemplar -> exemplar.getStatus() == StatusExemplar.EMPRESTADO)
                .count();

        return (double) emprestados / emCirculacao;
    }

    @Override
    public List<ItemView> itensMaisEmprestados(int n) {
        if (n <= 0) {
            throw new DadosInvalidosException(
                    "A quantidade de itens deve ser maior que zero.");
        }

        return emprestimos.listarTodosEmprestimos().stream()
                .collect(Collectors.groupingBy(
                        emprestimo -> emprestimo.getExemplar().getItem(),
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(MAIS_EMPRESTADOS_PRIMEIRO)
                .limit(n)
                .map(entrada -> acervo.paraView(entrada.getKey()))
                .toList();
    }

    @Override
    public List<UsuarioView> usuariosComAtraso(LocalDate data) {
        if (data == null) {
            throw new DadosInvalidosException("A data é obrigatória.");
        }

        return emprestimos.listarTodosEmprestimos().stream()
                .filter(emprestimo -> emprestimo.estaAtrasadoEm(data))
                .map(Emprestimo::getUsuario)
                .distinct()
                .sorted(Comparator.comparing(Usuario::getMatricula))
                .map(usuarios::paraView)
                .toList();
    }

    /** Não faz parte da Entrega 3: o contrato exige o método, mas ele não é cobrado. */
    @Override
    public int importarItensEmLote(Path arquivo) {
        throw new UnsupportedOperationException(
                "A importação em lote não faz parte desta entrega.");
    }

    private Stream<Exemplar> exemplares() {
        return acervo.itens().stream()
                .flatMap(jogo -> jogo.getExemplares().stream());
    }
}