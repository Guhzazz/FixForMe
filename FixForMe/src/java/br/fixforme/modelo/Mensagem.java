package br.fixforme.modelo;

import java.time.LocalDateTime;

public class Mensagem {
    public long id;
    public long conversaId;
    /** 0 = aviso do sistema (ex.: "Pedido enviado em 12/11"). */
    public long autorId;
    public String texto;
    public LocalDateTime instante;
    public boolean lida;
}
