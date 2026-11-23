package br.fixforme.modelo;

import java.util.List;

/** Plano de divulgação do prestador. O "peso" entra no cálculo de relevância da busca. */
public enum Plano {
    GRATUITO("Gratuito", 0, "R$ 0", false,
            List.of("Uso normal da plataforma", "Depende das suas avaliações e da relevância orgânica para ser encontrado")),
    BRONZE("Bronze", 1, "R$ 19,90", false,
            List.of("Impulsiona a sua aparição nas buscas")),
    PRATA("Prata", 2, "R$ 39,90", true,
            List.of("Prioridade sobre Bronze e gratuitas", "Métricas estatísticas mais detalhadas")),
    OURO("Ouro", 3, "R$ 69,90", true,
            List.of("Prioridade sobre Prata, Bronze e gratuitas", "Métricas estatísticas mais detalhadas"));

    private final String rotulo;
    private final int peso;
    private final String preco;
    private final boolean metricasDetalhadas;
    private final List<String> beneficios;

    Plano(String rotulo, int peso, String preco, boolean metricasDetalhadas, List<String> beneficios) {
        this.rotulo = rotulo;
        this.peso = peso;
        this.preco = preco;
        this.metricasDetalhadas = metricasDetalhadas;
        this.beneficios = beneficios;
    }

    public String rotulo() { return rotulo; }
    public int peso() { return peso; }
    public String preco() { return preco; }
    public boolean metricasDetalhadas() { return metricasDetalhadas; }
    public List<String> beneficios() { return beneficios; }
}
