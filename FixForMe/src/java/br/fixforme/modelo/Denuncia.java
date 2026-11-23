package br.fixforme.modelo;

import java.time.LocalDateTime;

public class Denuncia {
    public long id;
    public long autorId;
    public long alvoId;
    public String motivo;
    public String detalhes;
    public LocalDateTime criadaEm;
}
