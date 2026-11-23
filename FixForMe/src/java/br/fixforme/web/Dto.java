package br.fixforme.web;

import java.util.List;

/**
 * DTOs: os "formatos" das mensagens trocadas com o JavaScript (viram JSON automaticamente).
 *
 *  - os que terminam em "Req" são o que a tela ENVIA (corpo do POST/PUT);
 *  - os que terminam em "DTO" são o que a tela RECEBE.
 *
 * Os nomes dos campos dos "Req" são iguais aos atributos name="..." dos formulários HTML.
 * Datas e horas já vão como texto formatado ("12/11/2026"): quem formata é o Java.
 */
public final class Dto {

    private Dto() {}

    // ================================================================ conta e sessão
    public record SessaoDTO(boolean logado, long id, String nome, String iniciais, String corFoto, boolean ehPrestador,
                            int notificacoesContratar, int notificacoesPrestacao) {}

    public record LoginReq(String email, String senha) {}

    public record CadastroContratanteReq(String nome, String email, String telefone, String senha, String confirmaSenha) {}

    public record CadastroPrestadorReq(String nome, String email, String telefone, String cpf, String nascimento,
                                       String endereco, String genero, List<String> categoria, String cidade,
                                       String senha, String confirmaSenha) {}

    public record TornarSePrestadorReq(String cpf, String nascimento, String endereco, String genero,
                                       List<String> categoria, String cidade) {}

    public record AvaliacaoDTO(String autor, String iniciais, String corFoto, double nota, String comentario, String data) {}

    public record MinhaContaDTO(String nome, String email, String telefone, String iniciais, String corFoto,
                                double nota, int qtdAvaliacoes, int servicosContratados, int servicosFinalizados,
                                List<AvaliacaoDTO> avaliacoes) {}

    public record AtualizarContaReq(String nome, String email, String telefone, String novaSenha) {}

    // ================================================================ prestadores
    public record PrestadorResumoDTO(long id, String nome, String categoria, double nota, int servicosConcluidos,
                                     String plano, String cidade, String iniciais, String corFoto) {}

    public record PerfilPublicoDTO(long id, String nome, String iniciais, String corFoto, List<String> categorias,
                                   String plano, String cidade, double nota, int qtdAvaliacoes, int servicosConcluidos,
                                   String descricao, List<String> certificados, List<AvaliacaoDTO> avaliacoes) {}

    public record PerfilPrestadorDTO(String nome, String email, String telefone, String iniciais, String corFoto,
                                     List<String> categorias, String descricao, boolean ativo, String cidade,
                                     List<String> certificados,
                                     double notaPrestador, int qtdPrestador, int servicosConcluidos,
                                     double notaCliente, int qtdCliente, int servicosContratados,
                                     List<AvaliacaoDTO> avaliacoesPrestador, List<AvaliacaoDTO> avaliacoesCliente) {}

    /** "status" vem do campo de opção da tela: "Ativo" ou "Inativo". */
    public record AtualizarPerfilPrestadorReq(String nome, String email, String telefone, List<String> categoria,
                                              String descricao, String status, String cidade) {}

    public record PessoaDTO(long id, String nome, String iniciais, String corFoto, String papel) {}

    public record ContratanteDTO(long id, String nome, String iniciais, String corFoto, double nota, int qtdAvaliacoes,
                                 int servicosContratados, List<AvaliacaoDTO> avaliacoes) {}

    public record PlanoDTO(String codigo, String rotulo, String preco, List<String> beneficios, boolean atual) {}

    public record PlanosDTO(String atual, List<PlanoDTO> planos) {}

    public record EscolherPlanoReq(String plano) {}

    public record MetricasDTO(String plano, boolean detalhadas, int totalAcessos, int totalAparicoes,
                              List<Integer> acessos, List<Integer> aparicoes) {}

    // ================================================================ serviços (pedidos)
    public record NovoPedidoReq(long prestadorId, String descricao, String cidade, String endereco) {}

    public record IdDTO(long id) {}

    /** Botão que a tela pode mostrar. Quem decide QUAIS botões existem é o Java (estado do serviço). */
    public record AcaoDTO(String id, String rotulo) {}

    /** Uma linha das listas "Meus serviços" e "Pedidos". */
    public record ServicoItemDTO(long id, String titulo, String legenda, String iniciais, String corFoto,
                                 String selo, String seloTipo, long conversaId, List<AcaoDTO> acoes) {}

    public record MeusServicosDTO(List<ServicoItemDTO> emAndamento, List<ServicoItemDTO> finalizados) {}

    public record RecebidosDTO(double nota, int servicosConcluidos, String plano,
                               List<ServicoItemDTO> novos, List<ServicoItemDTO> emAndamento,
                               List<ServicoItemDTO> finalizados) {}

    /** estado: "ok" (feito), "now" (é a vez) ou "" (ainda não). */
    public record PassoDTO(String estado, String titulo, String detalhe) {}

    public record ServicoDetalheDTO(long id, String titulo, String descricao, String selo, String seloTipo,
                                    String criadoEm, String local, PessoaDTO outro, double notaOutro,
                                    long conversaId, List<PassoDTO> passos, List<AcaoDTO> acoes,
                                    boolean euSouContratante, boolean podeAvaliar, String textoAvaliacao) {}

    public record MotivoReq(String motivo, String detalhes) {}

    public record AvaliarPaginaDTO(PessoaDTO alvo, String servico, String aviso, boolean pode, String bloqueio) {}

    public record EnviarAvaliacaoReq(int nota, String comentario) {}

    public record DenunciaReq(long alvoId, String motivo, String detalhes) {}

    // ================================================================ conversas e notificações
    public record ConversaItemDTO(long id, String nome, String iniciais, String corFoto, String ultima, int naoLidas,
                                  String etiqueta, String pagina) {}

    /** tipo: "minha", "outro" ou "sistema". */
    public record MensagemDTO(long id, String tipo, String texto, String hora) {}

    public record ConversaDTO(PessoaDTO outro, List<MensagemDTO> mensagens) {}

    public record EnviarMensagemReq(String texto) {}

    public record AbrirConversaReq(long prestadorId) {}

    public record NotificacaoDTO(long id, String icone, String quem, String texto, String quando, String link, boolean nova) {}
}
