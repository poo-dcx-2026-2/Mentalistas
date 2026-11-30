package br.ufpb.dcx.poo.biblioteca.persistencia;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Um arquivo de texto com um registro por linha e campos separados por ";".
 * Não conhece o domínio: só grava e lê linhas de campos.
 *
 * <p>A gravação é em duas fases: primeiro um arquivo temporário, depois a
 * troca pelo definitivo. Uma falha no meio da escrita nunca deixa o arquivo
 * definitivo pela metade.</p>
 */
public class ArquivoDeTabela {

    private static final String SEPARADOR = ";";

    private final Path arquivo;
    private final Path temporario;
    private final int colunas;

    public ArquivoDeTabela(Path pasta, String nome, int colunas) {
        this.arquivo = pasta.resolve(nome);
        this.temporario = pasta.resolve(nome + ".tmp");
        this.colunas = colunas;
    }

    public String nome() {
        return arquivo.getFileName().toString();
    }

    public void gravarTemporario(List<String[]> registros)
            throws PersistenciaException {
        try {
            Files.createDirectories(arquivo.getParent());
            try (BufferedWriter saida = Files.newBufferedWriter(
                    temporario, StandardCharsets.UTF_8)) {
                for (String[] registro : registros) {
                    saida.write(String.join(SEPARADOR, registro));
                    saida.newLine();
                }
            }
        } catch (IOException e) {
            throw ErrosDePersistencia.falha(
                    "Não foi possível gravar " + temporario, e);
        }
    }

    /** Troca o arquivo definitivo pelo temporário já gravado. */
    public void publicar() throws PersistenciaException {
        try {
            try {
                Files.move(temporario, arquivo,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw ErrosDePersistencia.falha(
                    "Não foi possível gravar " + arquivo, e);
        }
    }

    /** Apaga o temporário, se existir. Usado quando a gravação falhou. */
    public void descartarTemporario() {
        temporario.toFile().delete();
    }

    /** Arquivo ausente equivale a tabela vazia. */
    public List<String[]> ler() throws PersistenciaException {
        List<String[]> registros = new ArrayList<>();

        if (Files.notExists(arquivo)) {
            return registros;
        }

        try (BufferedReader entrada = Files.newBufferedReader(
                arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numero = 0;
            while ((linha = entrada.readLine()) != null) {
                numero++;
                registros.add(interpretar(linha, numero));
            }
        } catch (IOException e) {
            throw ErrosDePersistencia.falha(
                    "Não foi possível ler " + arquivo, e);
        }

        return registros;
    }

    private String[] interpretar(String linha, int numero)
            throws PersistenciaException {
        String[] campos = linha.split(SEPARADOR, -1);

        if (campos.length != colunas) {
            throw new PersistenciaException(
                    "Linha " + numero + " mal formada em " + nome()
                            + ": esperava " + colunas + " campos e havia "
                            + campos.length);
        }
        return campos;
    }
}
