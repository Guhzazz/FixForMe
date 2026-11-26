package br.fixforme.modelo;

import java.time.LocalDateTime;

public class Notificacao {
    public long id;
    public long usuarioId;
    /** "contratar" (aparece na área do contratante) ou "prestacao" (área do prestador). */
    public String area;
    public String icone;       // msg, check, briefcase, award
    public String quem;        // parte em negrito (nome da pessoa)
    public String texto;
    public String link;
    public LocalDateTime instante;
    public boolean lida;
}
