package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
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

    private Stream<Exemplar> exemplares() {
        return acervo.itens().stream()
                .flatMap(jogo -> jogo.getExemplares().stream());
    }

    @Override
    public List<ItemView> itensMaisEmprestados(int n) {
        throw new UnsupportedOperationException("E3: itensMaisEmprestados");
    }

    @Override
    public List<UsuarioView> usuariosComAtraso(LocalDate data) {
        throw new UnsupportedOperationException("E3: usuariosComAtraso");
    }

    /** Não faz parte da Entrega 3: o contrato exige o método, mas ele não é cobrado. */
    @Override
    public int importarItensEmLote(Path arquivo) {
        throw new UnsupportedOperationException(
                "A importação em lote não faz parte desta entrega.");
    }
}