package br.fixforme.comum;

import java.util.List;

/** Listas fixas usadas em formulários e validações. */
public final class Catalogo {

    private Catalogo() {}

    public static final List<String> CATEGORIAS =
            List.of("Encanador", "Eletricista", "Pintor", "Pedreiro", "Marceneiro", "Diarista", "Jardineiro");

    public static final List<String> GENEROS = List.of("Homem", "Mulher", "Outro/Outra");
}
