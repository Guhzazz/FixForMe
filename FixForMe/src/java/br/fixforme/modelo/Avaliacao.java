package br.fixforme.modelo;

import java.time.LocalDateTime;

/** Nota e comentário que um lado deixa para o outro depois de um serviço finalizado. */
public class Avaliacao {
    public long id;
    public long servicoId;
    public long autorId;
    public long alvoId;
    /** true: o alvo foi avaliado como PRESTADOR (por um cliente); false: como CLIENTE (por um prestador). */
    public boolean alvoComoPrestador;
    public int nota;                  // 1 a 5
    public String comentario;
    public LocalDateTime data;
}
