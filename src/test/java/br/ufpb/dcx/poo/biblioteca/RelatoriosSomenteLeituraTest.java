package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** §2.1: os relatórios só leem o estado. Fotografia pelo contrato, antes e depois de consultar. */
class RelatoriosSomenteLeituraTest extends TesteDeRelatorios {

    private static final LocalDate DEPOIS_DO_PRAZO = SEGUNDA.plusDays(30);

    /** Cenário com de tudo: empréstimo ativo, devolvido, atrasado, exemplar baixado e fila de reserva. */
    private void montarCenarioCompleto() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 2);
        item("L2", "Azul", "Estratégia", 1);
        item("L3", "Dixit", null, 2);
        usuario("U1");
        usuario("U2");
        usuario("U3");

        emprestarEDevolver("L1-1", "U1", SEGUNDA);
        emprestar("L1-2", "U1", SEGUNDA);
        emprestar("L2-1", "U2", SEGUNDA.plusDays(1));
        biblioteca.acervo().baixarExemplar("L3-2");
        biblioteca.emprestimos().reservar("L2", "U3", SEGUNDA.plusDays(2));
    }

    /** Tudo o que o contrato deixa observar, numa lista comparável (records têm equals). */
    private static List<Object> fotografia(Biblioteca b) throws BibliotecaException {
        List<Object> foto = new ArrayList<>();
        foto.add(b.acervo().listarItens());
        for (var item : b.acervo().listarItens()) {
            foto.add(b.acervo().listarExemplares(item.codigo()));
            foto.add(b.emprestimos().listarReservas(item.codigo()));
        }
        foto.add(b.usuarios().listarUsuarios());
        for (var usuario : b.usuarios().listarUsuarios()) {
            foto.add(b.emprestimos().listarEmprestimosDoUsuario(usuario.matricula()));
        }
        foto.add(b.emprestimos().listarAtrasados(DEPOIS_DO_PRAZO));
        return foto;
    }

    private static void consultarOsQuatroRelatorios(RelatorioService r) {
        r.emprestimosPorCategoria();
        r.taxaDeOcupacaoDoAcervo();
        r.itensMaisEmprestados(10);
        r.usuariosComAtraso(DEPOIS_DO_PRAZO);
    }

    @Test
    @DisplayName("Chamar os quatro relatórios não altera itens, exemplares, usuários, empréstimos nem reservas")
    void relatoriosNaoAlteramOEstado() throws BibliotecaException {
        montarCenarioCompleto();
        List<Object> antes = fotografia(biblioteca);

        consultarOsQuatroRelatorios(biblioteca.relatorios());

        assertEquals(antes, fotografia(biblioteca));
    }

    @Test
    @DisplayName("Chamar duas vezes devolve o mesmo resultado")
    void relatoriosSaoRepetiveis() throws BibliotecaException {
        montarCenarioCompleto();
        RelatorioService r = biblioteca.relatorios();

        assertEquals(r.emprestimosPorCategoria(), r.emprestimosPorCategoria());
        assertEquals(r.taxaDeOcupacaoDoAcervo(), r.taxaDeOcupacaoDoAcervo());
        assertEquals(r.itensMaisEmprestados(10), r.itensMaisEmprestados(10));
        assertEquals(r.usuariosComAtraso(DEPOIS_DO_PRAZO), r.usuariosComAtraso(DEPOIS_DO_PRAZO));
    }

    @Test
    @DisplayName("Argumento inválido lança exceção sem alterar o estado")
    void argumentoInvalidoNaoAlteraOEstado() throws BibliotecaException {
        montarCenarioCompleto();
        List<Object> antes = fotografia(biblioteca);

        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.relatorios().itensMaisEmprestados(0));
        assertThrows(DadosInvalidosException.class,
                () -> biblioteca.relatorios().usuariosComAtraso(null));

        assertEquals(antes, fotografia(biblioteca));
    }

    @Test
    @DisplayName("Relatórios refletem mudanças feitas depois de pedir relatorios()")
    void relatoriosRefletemMudancasPosteriores() throws BibliotecaException {
        item("L1", "Catan", "Estratégia", 1);
        usuario("U1");
        RelatorioService r = biblioteca.relatorios();
        assertEquals(0.0, r.taxaDeOcupacaoDoAcervo(), 1e-9);

        emprestar("L1-1", "U1", SEGUNDA);

        assertEquals(1.0, r.taxaDeOcupacaoDoAcervo(), 1e-9);
    }
}