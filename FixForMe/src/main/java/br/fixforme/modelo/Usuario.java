package br.fixforme.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma conta. Todo mundo é contratante; quem tem "ehPrestador = true" também é prestador
 * (por isso o prestador herda tudo do contratante).
 *
 * Campos públicos para o exemplo ficar curto. No projeto com banco, troque por
 * campos privados + getters/setters (ou JPA).
 */
public class Usuario {
    public long id;
    public String nome;
    public String email;
    public String senha;          // texto puro SÓ no protótipo; no sistema real guarde um hash (BCrypt)
    public String telefone;
    public String corFoto;        // ph1..ph6: cor da foto provisória
    public java.time.LocalDate criadoEm = java.time.LocalDate.now();

    // ---- reputação como contratante (notas dadas por prestadores)
    public double notaBaseContratante;   // histórico "importado", para as telas já nascerem com nota
    public int qtdBaseContratante;

    // ---- só para prestadores
    public boolean ehPrestador;
    public String cpf;
    public String endereco;
    public String genero;
    public String descricao = "";
    public String cidadeAtuacao = "";
    public boolean perfilAtivo = true;
    public Plano plano = Plano.GRATUITO;
    public List<String> categorias = new ArrayList<>();
    public List<String> certificados = new ArrayList<>();
    public double notaBasePrestador;     // histórico importado (nota como prestador)
    public int qtdBasePrestador;
    public int concluidosBase;           // serviços concluídos antes do sistema começar
}
