package br.ufpb.dcx.poo.biblioteca.persistencia;

import java.nio.file.Path;

/** Onde ficam os arquivos: "dados/" ou o valor de -Dbiblioteca.dados. */
public final class DiretorioDeDados {

    public static final String PROPRIEDADE = "biblioteca.dados";

    private DiretorioDeDados() { }

    /**
     * Lido a cada chamada, nunca guardado: os testes definem a propriedade
     * depois de criar a biblioteca.
     */
    public static Path atual() {
        return Path.of(System.getProperty(PROPRIEDADE, "dados"));
    }
}
