package br.fixforme.modelo;

/** Uma conversa entre UM contratante e UM prestador. Vários serviços entre os dois cabem na mesma conversa. */
public class Conversa {
    public long id;
    public long contratanteId;
    public long prestadorId;

    public boolean ehContratante(Usuario eu) { return contratanteId == eu.id; }

    /** Id da outra pessoa da conversa. */
    public long outroLado(Usuario eu) { return ehContratante(eu) ? prestadorId : contratanteId; }
}
