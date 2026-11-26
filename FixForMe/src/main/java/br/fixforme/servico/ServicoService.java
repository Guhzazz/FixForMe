package br.fixforme.servico;

import br.fixforme.comum.Excecoes.NaoEncontradoException;
import br.fixforme.comum.Excecoes.ProibidoException;
import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Avaliacao;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Conversa;
import br.fixforme.modelo.Servico;
import br.fixforme.modelo.Servico.Estado;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.AcaoDTO;
import br.fixforme.web.Dto.AvaliarPaginaDTO;
import br.fixforme.web.Dto.EnviarAvaliacaoReq;
import br.fixforme.web.Dto.IdDTO;
import br.fixforme.web.Dto.MeusServicosDTO;
import br.fixforme.web.Dto.MotivoReq;
import br.fixforme.web.Dto.NovoPedidoReq;
import br.fixforme.web.Dto.PassoDTO;
import br.fixforme.web.Dto.PessoaDTO;
import br.fixforme.web.Dto.RecebidosDTO;
import br.fixforme.web.Dto.ServicoDetalheDTO;
import br.fixforme.web.Dto.ServicoItemDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * O ciclo de vida de um serviço:
 *
 *   AGUARDANDO_ACEITE --(prestador aceita)--> EM_ANDAMENTO --(os DOIS concluem)--> FINALIZADO
 *          |                                        |
 *          +--(prestador recusa)--> RECUSADO        +--(qualquer lado cancela)--> CANCELADO
 *          +--(contratante cancela)--> CANCELADO
 *
 * Depois de FINALIZADO, cada lado pode avaliar o outro (uma vez).
 * É aqui que se decide QUAIS BOTÕES cada pessoa vê em cada estado (método acoes).
 */
@Service
public class ServicoService {

    private final Banco banco;
    private final ReputacaoService reputacao;
    private final ConversaService conversas;
    private final NotificacaoService notificacoes;

    public ServicoService(Banco banco, ReputacaoService reputacao, ConversaService conversas, NotificacaoService notificacoes) {
        this.banco = banco;
        this.reputacao = reputacao;
        this.conversas = conversas;
        this.notificacoes = notificacoes;
    }

    // ================================================================ criar

    public IdDTO criar(Usuario eu, NovoPedidoReq r) {
        Usuario prestador = banco.usuario(r.prestadorId());
        if (prestador == null || !prestador.ehPrestador) throw new NaoEncontradoException("Prestador não encontrado.");
        if (prestador.id == eu.id) throw new RegraDeNegocioException("Você não pode fazer um pedido para você mesmo.");
        if (!prestador.perfilAtivo) throw new RegraDeNegocioException("Este prestador não está recebendo pedidos no momento.");
        if (Formatos.vazio(r.descricao()) || r.descricao().strip().length() < 10) {
            throw new RegraDeNegocioException("Descreva o problema com um pouco mais de detalhe (mínimo de 10 letras).");
        }
        if (r.descricao().length() > 2000) throw new RegraDeNegocioException("A descrição é muito longa (máximo de 2000 letras).");
        if (Formatos.vazio(r.cidade())) throw new RegraDeNegocioException("Informe a cidade onde o serviço será feito.");
        if (Formatos.vazio(r.endereco())) throw new RegraDeNegocioException("Informe o endereço do serviço.");

        // o local do serviço precisa estar na cidade em que o prestador trabalha
        String pedida = Formatos.normalizar(r.cidade());
        String atende = Formatos.normalizar(prestador.cidadeAtuacao);
        if (!(atende.contains(pedida) || pedida.contains(atende))) {
            throw new RegraDeNegocioException("Este prestador atua em " + prestador.cidadeAtuacao
                    + ". Informe um local nessa cidade ou escolha outro prestador.");
        }

        Servico s = new Servico();
        s.id = banco.proximoId();
        s.contratanteId = eu.id;
        s.prestadorId = prestador.id;
        s.descricao = r.descricao().strip();
        s.cidade = r.cidade().strip();
        s.endereco = r.endereco().strip();
        s.criadoEm = LocalDateTime.now();
        banco.inserir(s);

        Conversa c = conversas.obterOuCriar(eu.id, prestador.id);
        conversas.aviso(c, "Pedido enviado em " + Formatos.diaMes(s.criadoEm) + " · " + Formatos.titulo(s.descricao));
        notificacoes.criar(prestador.id, "prestacao", "briefcase", eu.nome,
                "fez um novo pedido: “" + Formatos.titulo(s.descricao) + "”", "prestador-servico-detalhe.html?id=" + s.id);
        return new IdDTO(s.id);
    }

    // ================================================================ listas

    public MeusServicosDTO meus(Usuario eu) {
        List<Servico> meus = banco.servicos.stream().filter(s -> s.contratanteId == eu.id)
                .sorted(Comparator.comparing((Servico s) -> s.criadoEm).reversed()).toList();
        return new MeusServicosDTO(
                item(meus, eu, Estado.AGUARDANDO_ACEITE, Estado.EM_ANDAMENTO),
                item(meus, eu, Estado.FINALIZADO));
    }

    public RecebidosDTO recebidos(Usuario eu) {
        if (!eu.ehPrestador) throw new ProibidoException("Área exclusiva de prestadores.");
        List<Servico> recebidos = banco.servicos.stream().filter(s -> s.prestadorId == eu.id)
                .sorted(Comparator.comparing((Servico s) -> s.criadoEm).reversed()).toList();
        return new RecebidosDTO(reputacao.notaComoPrestador(eu), reputacao.servicosConcluidos(eu), eu.plano.rotulo(),
                item(recebidos, eu, Estado.AGUARDANDO_ACEITE),
                item(recebidos, eu, Estado.EM_ANDAMENTO),
                item(recebidos, eu, Estado.FINALIZADO));
    }

    private List<ServicoItemDTO> item(List<Servico> servicos, Usuario eu, Estado... estados) {
        List<Estado> aceitos = List.of(estados);
        return servicos.stream().filter(s -> aceitos.contains(s.estado)).map(s -> {
            boolean souContratante = s.contratanteId == eu.id;
            Usuario outro = banco.usuario(souContratante ? s.prestadorId : s.contratanteId);
            String legenda = souContratante ? outro.nome : outro.nome + " · pedido " + quando(s.criadoEm);
            return new ServicoItemDTO(s.id, Formatos.titulo(s.descricao), legenda, Formatos.iniciais(outro.nome),
                    outro.corFoto, selo(s, eu), tipoDoSelo(s, eu), conversaDe(s).id, acoes(s, eu));
        }).toList();
    }

    private String quando(LocalDateTime t) {
        long dias = ChronoUnit.DAYS.between(t.toLocalDate(), LocalDate.now());
        return dias == 0 ? "de hoje" : dias == 1 ? "de ontem" : "de " + Formatos.diaMes(t);
    }

    // ================================================================ detalhe

    public ServicoDetalheDTO detalhe(Usuario eu, long id) {
        Servico s = exigirParticipante(eu, id);
        boolean souContratante = s.contratanteId == eu.id;
        Usuario outro = banco.usuario(souContratante ? s.prestadorId : s.contratanteId);
        Conversa c = conversas.obterOuCriar(s.contratanteId, s.prestadorId);
        double notaOutro = souContratante ? reputacao.notaComoPrestador(outro) : reputacao.notaComoContratante(outro);
        String papel = souContratante ? String.join(", ", outro.categorias) : "Cliente";
        boolean jaAvaliou = souContratante ? s.avaliadoPeloContratante : s.avaliadoPeloPrestador;
        boolean podeAvaliar = s.estado == Estado.FINALIZADO && !jaAvaliou;
        String textoAvaliacao = podeAvaliar ? "Você já pode avaliar."
                : jaAvaliou ? "Você já avaliou este serviço."
                : s.estado == Estado.EM_ANDAMENTO || s.estado == Estado.AGUARDANDO_ACEITE
                ? "Disponível depois que você e " + (souContratante ? "o prestador" : "o cliente") + " confirmarem a conclusão."
                : "Este serviço não será avaliado.";
        return new ServicoDetalheDTO(s.id, Formatos.titulo(s.descricao), s.descricao, selo(s, eu), tipoDoSelo(s, eu),
                Formatos.data(s.criadoEm), s.endereco + " · " + s.cidade,
                new PessoaDTO(outro.id, outro.nome, Formatos.iniciais(outro.nome), outro.corFoto, papel), notaOutro,
                c.id, passos(s, souContratante, outro), acoes(s, eu), souContratante, podeAvaliar, textoAvaliacao);
    }

    private List<PassoDTO> passos(Servico s, boolean souContratante, Usuario outro) {
        List<PassoDTO> l = new ArrayList<>();
        l.add(new PassoDTO("ok", souContratante ? "Pedido enviado" : "Pedido recebido", Formatos.data(s.criadoEm)));

        if (s.estado == Estado.RECUSADO || s.estado == Estado.CANCELADO) {
            String quem = s.canceladoPor == 0 ? "" : banco.usuario(s.canceladoPor).nome;
            l.add(new PassoDTO("ok", s.estado == Estado.RECUSADO ? "Pedido recusado" : "Serviço cancelado",
                    quem + (s.motivoCancelamento == null ? "" : " · " + s.motivoCancelamento)));
            return l;
        }

        boolean aceito = s.aceitoEm != null;
        boolean euConcluiu = souContratante ? s.concluidoPeloContratante : s.concluidoPeloPrestador;
        boolean outroConcluiu = souContratante ? s.concluidoPeloPrestador : s.concluidoPeloContratante;
        String primeiroNome = outro.nome.split(" ")[0];

        l.add(aceito
                ? new PassoDTO("ok", souContratante ? "Aceito pelo prestador" : "Você aceitou o pedido", Formatos.data(s.aceitoEm))
                : new PassoDTO("", souContratante ? "Aguardando o prestador aceitar" : "Aguardando a sua resposta", ""));
        l.add(euConcluiu
                ? new PassoDTO("ok", "Você confirmou a conclusão", "")
                : new PassoDTO("", outroConcluiu ? "Falta a sua confirmação" : "Aguardando a conclusão do serviço",
                        "Use o botão “Marcar como concluído” quando o serviço terminar"));
        l.add(outroConcluiu
                ? new PassoDTO("ok", primeiroNome + " confirmou a conclusão", "")
                : new PassoDTO("", "Confirmação de " + primeiroNome, "Os dois precisam confirmar"));
        l.add(s.estado == Estado.FINALIZADO
                ? new PassoDTO("ok", "Avaliação liberada", "Os dois já podem se avaliar")
                : new PassoDTO("", "Avaliação liberada", "Quando os dois confirmarem"));

        // o primeiro passo que falta é "a vez" (círculo roxo na tela)
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i).estado().isEmpty()) {
                l.set(i, new PassoDTO("now", l.get(i).titulo(), l.get(i).detalhe()));
                break;
            }
        }
        return l;
    }

    // ================================================================ ações (mudam o estado)

    public void aceitar(Usuario eu, long id) {
        Servico s = exigirParticipante(eu, id);
        if (s.prestadorId != eu.id) throw new ProibidoException("Só o prestador pode aceitar o pedido.");
        if (s.estado != Estado.AGUARDANDO_ACEITE) throw new RegraDeNegocioException("Este pedido não está mais aguardando resposta.");
        s.estado = Estado.EM_ANDAMENTO;
        s.aceitoEm = LocalDateTime.now();
        banco.atualizar(s);
        conversas.aviso(conversaDe(s), eu.nome + " aceitou o pedido");
        avisarOutro(s, eu, "briefcase", "aceitou o seu pedido “" + Formatos.titulo(s.descricao) + "”");
    }

    public void recusar(Usuario eu, long id, MotivoReq r) {
        Servico s = exigirParticipante(eu, id);
        if (s.prestadorId != eu.id) throw new ProibidoException("Só o prestador pode recusar o pedido.");
        if (s.estado != Estado.AGUARDANDO_ACEITE) throw new RegraDeNegocioException("Este pedido não está mais aguardando resposta.");
        encerrar(s, eu, Estado.RECUSADO, r);
        conversas.aviso(conversaDe(s), eu.nome + " recusou o pedido");
        avisarOutro(s, eu, "x", "recusou o seu pedido “" + Formatos.titulo(s.descricao) + "”");
    }

    public void cancelar(Usuario eu, long id, MotivoReq r) {
        Servico s = exigirParticipante(eu, id);
        boolean podeCancelar = s.estado == Estado.EM_ANDAMENTO
                || (s.estado == Estado.AGUARDANDO_ACEITE && s.contratanteId == eu.id);
        if (!podeCancelar) throw new RegraDeNegocioException("Este serviço não pode mais ser cancelado.");
        encerrar(s, eu, Estado.CANCELADO, r);
        conversas.aviso(conversaDe(s), eu.nome + " cancelou o serviço “" + Formatos.titulo(s.descricao) + "”");
        avisarOutro(s, eu, "x", "cancelou o serviço “" + Formatos.titulo(s.descricao) + "”");
    }

    /** Cada lado aperta "Marcar como concluído". Quando os dois apertaram, o serviço fica FINALIZADO. */
    public void concluir(Usuario eu, long id) {
        Servico s = exigirParticipante(eu, id);
        if (s.estado != Estado.EM_ANDAMENTO) throw new RegraDeNegocioException("Só dá para concluir um serviço em andamento.");
        boolean souContratante = s.contratanteId == eu.id;
        if (souContratante ? s.concluidoPeloContratante : s.concluidoPeloPrestador) {
            throw new RegraDeNegocioException("Você já confirmou a conclusão. Falta a outra pessoa confirmar.");
        }
        if (souContratante) s.concluidoPeloContratante = true; else s.concluidoPeloPrestador = true;
        boolean finalizado = s.concluidoPeloContratante && s.concluidoPeloPrestador;
        if (finalizado) s.estado = Estado.FINALIZADO;
        banco.atualizar(s);

        String titulo = Formatos.titulo(s.descricao);
        if (finalizado) {
            conversas.aviso(conversaDe(s), "Serviço finalizado: “" + titulo + "”");
            Usuario contratante = banco.usuario(s.contratanteId);
            Usuario prestador = banco.usuario(s.prestadorId);
            notificacoes.criar(contratante.id, "contratar", "award", "",
                    "Avaliação liberada: avalie " + prestador.nome + " pelo serviço “" + titulo + "”", "avaliar-prestador.html?servico=" + s.id);
            notificacoes.criar(prestador.id, "prestacao", "award", "",
                    "Avaliação liberada: avalie " + contratante.nome + " pelo serviço “" + titulo + "”", "avaliar-cliente.html?servico=" + s.id);
        } else {
            conversas.aviso(conversaDe(s), eu.nome + " marcou o serviço como concluído");
            avisarOutro(s, eu, "check", "marcou “" + titulo + "” como concluído. Confirme para finalizar.");
        }
    }

    // ================================================================ avaliação

    public AvaliarPaginaDTO paginaDeAvaliacao(Usuario eu, long id) {
        Servico s = exigirParticipante(eu, id);
        boolean souContratante = s.contratanteId == eu.id;
        Usuario alvo = banco.usuario(souContratante ? s.prestadorId : s.contratanteId);
        String papel = souContratante ? String.join(", ", alvo.categorias) : "Cliente";
        String aviso = souContratante
                ? "Você só pode avaliar depois que os dois lados confirmaram a conclusão do serviço. Sua nota influencia a reputação do prestador."
                : "Sua avaliação ficará visível apenas para outros prestadores, para que saibam como foi trabalhar com este cliente.";
        String bloqueio = "";
        if (s.estado != Estado.FINALIZADO) bloqueio = "Você só pode avaliar depois que os dois lados confirmarem a conclusão do serviço.";
        else if (souContratante ? s.avaliadoPeloContratante : s.avaliadoPeloPrestador) bloqueio = "Você já avaliou este serviço.";
        return new AvaliarPaginaDTO(new PessoaDTO(alvo.id, alvo.nome, Formatos.iniciais(alvo.nome), alvo.corFoto, papel),
                Formatos.titulo(s.descricao), aviso, bloqueio.isEmpty(), bloqueio);
    }

    public void avaliar(Usuario eu, long id, EnviarAvaliacaoReq r) {
        Servico s = exigirParticipante(eu, id);
        boolean souContratante = s.contratanteId == eu.id;
        if (s.estado != Estado.FINALIZADO) throw new RegraDeNegocioException("Você só pode avaliar depois que os dois lados confirmarem a conclusão.");
        if (souContratante ? s.avaliadoPeloContratante : s.avaliadoPeloPrestador) throw new RegraDeNegocioException("Você já avaliou este serviço.");
        if (r.nota() < 1 || r.nota() > 5) throw new RegraDeNegocioException("Escolha uma nota de 1 a 5 estrelas.");
        if (r.comentario() != null && r.comentario().length() > 1000) throw new RegraDeNegocioException("O comentário é muito longo.");

        Avaliacao a = new Avaliacao();
        a.id = banco.proximoId();
        a.servicoId = s.id;
        a.autorId = eu.id;
        a.alvoId = souContratante ? s.prestadorId : s.contratanteId;
        a.alvoComoPrestador = souContratante;      // o contratante avalia o PRESTADOR; o prestador avalia o CLIENTE
        a.nota = r.nota();
        a.comentario = Formatos.vazio(r.comentario()) ? "" : r.comentario().strip();
        a.data = LocalDateTime.now();
        banco.inserir(a);
        if (souContratante) s.avaliadoPeloContratante = true; else s.avaliadoPeloPrestador = true;
        banco.atualizar(s);
    }

    // ================================================================ regras de botões e selos

    /** Quais botões a pessoa vê neste serviço. Fica aqui para a tela não repetir a regra. */
    List<AcaoDTO> acoes(Servico s, Usuario eu) {
        boolean souContratante = s.contratanteId == eu.id;
        List<AcaoDTO> l = new ArrayList<>();
        switch (s.estado) {
            case AGUARDANDO_ACEITE -> {
                if (!souContratante) {
                    l.add(new AcaoDTO("aceitar", "Aceitar"));
                    l.add(new AcaoDTO("recusar", "Recusar"));
                }
                l.add(new AcaoDTO("conversar", "Conversar"));
                if (souContratante) l.add(new AcaoDTO("cancelar", "Cancelar"));
            }
            case EM_ANDAMENTO -> {
                l.add(new AcaoDTO("conversar", "Conversar"));
                boolean jaConcluiu = souContratante ? s.concluidoPeloContratante : s.concluidoPeloPrestador;
                if (!jaConcluiu) l.add(new AcaoDTO("concluir", "Concluir"));
                l.add(new AcaoDTO("cancelar", "Cancelar"));
            }
            case FINALIZADO -> {
                boolean jaAvaliou = souContratante ? s.avaliadoPeloContratante : s.avaliadoPeloPrestador;
                l.add(jaAvaliou ? new AcaoDTO("avaliado", "Avaliado")
                        : new AcaoDTO("avaliar", souContratante ? "Avaliar prestador" : "Avaliar cliente"));
            }
            default -> { }
        }
        return l;
    }

    private String selo(Servico s, Usuario eu) {
        boolean souContratante = s.contratanteId == eu.id;
        return switch (s.estado) {
            case AGUARDANDO_ACEITE -> souContratante ? "Aguardando aceite" : "Aguardando você";
            case EM_ANDAMENTO -> "Em andamento";
            case FINALIZADO -> "Finalizado";
            case CANCELADO -> "Cancelado";
            case RECUSADO -> "Recusado";
        };
    }

    /** Cor do selo no CSS: "" (padrão), "wait" (amarelo), "ok" (verde) ou "off" (cinza). */
    private String tipoDoSelo(Servico s, Usuario eu) {
        return switch (s.estado) {
            case AGUARDANDO_ACEITE -> "wait";
            case FINALIZADO -> "ok";
            case CANCELADO, RECUSADO -> "off";
            default -> "";
        };
    }

    // ================================================================ internos

    private Servico exigirParticipante(Usuario eu, long id) {
        Servico s = banco.servico(id);
        if (s == null) throw new NaoEncontradoException("Serviço não encontrado.");
        if (s.contratanteId != eu.id && s.prestadorId != eu.id) throw new ProibidoException("Este serviço não é seu.");
        return s;
    }

    private Conversa conversaDe(Servico s) {
        return conversas.obterOuCriar(s.contratanteId, s.prestadorId);
    }

    private void encerrar(Servico s, Usuario eu, Estado novo, MotivoReq r) {
        if (r == null || Formatos.vazio(r.motivo())) throw new RegraDeNegocioException("Escolha o motivo.");
        s.estado = novo;
        s.canceladoPor = eu.id;
        s.motivoCancelamento = r.motivo() + (Formatos.vazio(r.detalhes()) ? "" : " — " + r.detalhes().strip());
        banco.atualizar(s);
    }

    /** Notifica a outra pessoa, na área certa (contratar ou prestação) e com o link da tela dela. */
    private void avisarOutro(Servico s, Usuario eu, String icone, String texto) {
        boolean souContratante = s.contratanteId == eu.id;
        long destino = souContratante ? s.prestadorId : s.contratanteId;
        String area = souContratante ? "prestacao" : "contratar";
        String link = (souContratante ? "prestador-servico-detalhe.html" : "cliente-servico-detalhe.html") + "?id=" + s.id;
        notificacoes.criar(destino, area, icone, eu.nome, texto, link);
    }
}
