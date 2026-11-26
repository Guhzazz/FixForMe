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
}
