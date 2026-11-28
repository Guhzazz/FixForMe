package br.fixforme.modelo;

import java.time.LocalDateTime;

/** Um pedido de serviço feito por um contratante a um prestador específico. */
public class Servico {

    public enum Estado { AGUARDANDO_ACEITE, EM_ANDAMENTO, FINALIZADO, CANCELADO, RECUSADO }

    public long id;
    public long contratanteId;
    public long prestadorId;
    public String descricao;          // só a descrição do problema; data, tempo e valor são combinados no chat
    public String cidade;             // onde o serviço será feito
    public String endereco;
    public LocalDateTime criadoEm;
    public LocalDateTime aceitoEm;
    public Estado estado = Estado.AGUARDANDO_ACEITE;

    // Cada lado confirma a conclusão; quando os dois confirmam o serviço fica FINALIZADO
    public boolean concluidoPeloContratante;
    public boolean concluidoPeloPrestador;

    // Depois de finalizado, cada lado avalia o outro uma única vez
    public boolean avaliadoPeloContratante;
    public boolean avaliadoPeloPrestador;

    public String motivoCancelamento;
    public long canceladoPor;

    // ---- "eu" é sempre um dos dois lados do serviço (o contratante ou o prestador)

    public boolean ehContratante(Usuario eu) { return contratanteId == eu.id; }

    /** Id da outra pessoa do serviço. */
    public long outroLado(Usuario eu) { return ehContratante(eu) ? prestadorId : contratanteId; }

    public boolean jaConcluiu(Usuario u) { return ehContratante(u) ? concluidoPeloContratante : concluidoPeloPrestador; }

    public boolean jaAvaliou(Usuario u) { return ehContratante(u) ? avaliadoPeloContratante : avaliadoPeloPrestador; }

    public void marcarConcluido(Usuario eu) {
        if (ehContratante(eu)) concluidoPeloContratante = true; else concluidoPeloPrestador = true;
    }

    public void marcarAvaliado(Usuario eu) {
        if (ehContratante(eu)) avaliadoPeloContratante = true; else avaliadoPeloPrestador = true;
    }
}
