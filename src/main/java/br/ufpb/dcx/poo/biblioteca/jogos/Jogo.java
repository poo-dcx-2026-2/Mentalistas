package br.ufpb.dcx.poo.biblioteca.jogos;

import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jogo {

    private final String codigo;
    private final String titulo;
    private final String autoria;
    private final String categoria;
    private final int ano;
    private int classificacaoIndicativa;
    private final List<Exemplar> exemplares = new ArrayList<>();
    private final FilaDeReservas fila = new FilaDeReservas();

    public Jogo(String codigo, String titulo, String autoria,
                String categoria, int ano) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autoria = autoria;
        this.categoria = categoria;
        this.ano = ano;
    }

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutoria() { return autoria; }
    public String getCategoria() { return categoria; }
    public int getAno() { return ano; }

    /** Visão somente leitura: quem quiser incluir usa adicionarExemplar. */
    public List<Exemplar> getExemplares() {
        return Collections.unmodifiableList(exemplares);
    }

    /**
     * Criador: o jogo é quem tem os exemplares, então é ele quem os cria.
     * Fica visível só no pacote: as regras (tombo repetido, por exemplo)
     * são conferidas pelo AcervoDeJogos antes de chamar.
     */
    Exemplar adicionarExemplar(String tombo) {
        Exemplar exemplar = new Exemplar(tombo, this);
        exemplares.add(exemplar);
        return exemplar;
    }

    public FilaDeReservas getFila() { return fila; }

    /** Especialista: quem tem os exemplares sabe quantos estão disponíveis. */
    public int exemplaresDisponiveis() {
        return (int) exemplares.stream()
                .filter(e -> e.getStatus() == StatusExemplar.DISPONIVEL)
                .count();
    }

    public boolean temExemplarDisponivel() {
        return exemplaresDisponiveis() > 0;
    }

    public int getClassificacaoIndicativa() {
        return classificacaoIndicativa;
    }

    /** Especialista: quem guarda a classificação sabe se uma idade a atende. */
    public boolean admiteIdade(int idade) {
        return idade >= classificacaoIndicativa;
    }

    public void definirClassificacaoIndicativa(int classificacaoIndicativa) {
        if (classificacaoIndicativa != 0
                && classificacaoIndicativa != 10
                && classificacaoIndicativa != 12
                && classificacaoIndicativa != 14
                && classificacaoIndicativa != 16
                && classificacaoIndicativa != 18) {
            throw new DadosInvalidosException(
                    "Classificação indicativa inválida.");
        }
        this.classificacaoIndicativa = classificacaoIndicativa;
    }
}