package br.ufpb.dcx.poo.biblioteca.persistencia;

import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Codifica texto livre em Base64 para que ";" e quebras de linha dentro de
 * títulos ou nomes não quebrem o formato. O texto nulo vira "~", símbolo
 * que não existe no alfabeto Base64.
 */
public final class CampoDeTexto {

    private static final String NULO = "~";

    private CampoDeTexto() { }

    public static String codificar(String texto) {
        if (texto == null) {
            return NULO;
        }
        return Base64.getEncoder().encodeToString(
                texto.getBytes(StandardCharsets.UTF_8));
    }

    public static String decodificar(String campo) throws PersistenciaException {
        if (NULO.equals(campo)) {
            return null;
        }
        try {
            return new String(Base64.getDecoder().decode(campo),
                    StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw ErrosDePersistencia.falha(
                    "Campo de texto inválido no arquivo: " + campo, e);
        }
    }
}
