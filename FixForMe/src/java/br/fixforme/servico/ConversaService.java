package br.fixforme.servico;

import br.fixforme.comum.Excecoes.NaoEncontradoException;
import br.fixforme.comum.Excecoes.ProibidoException;
import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Conversa;
import br.fixforme.modelo.Mensagem;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.ConversaDTO;
import br.fixforme.web.Dto.ConversaItemDTO;
import br.fixforme.web.Dto.IdDTO;
import br.fixforme.web.Dto.MensagemDTO;
import br.fixforme.web.Dto.PessoaDTO;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Chat. Existe UMA conversa por par (contratante, prestador); vários serviços entre os dois
 * aparecem na mesma conversa como avisos do sistema ("Pedido enviado em ...").
 */
@Service
public class ConversaService {

    private final Banco banco;
    private final NotificacaoService notificacoes;

    public ConversaService(Banco banco, NotificacaoService notificacoes) {
        this.banco = banco;
        this.notificacoes = notificacoes;
    }

    /** Usada quando um pedido é criado e quando o contratante clica em "Enviar mensagem" no perfil. */
    public Conversa obterOuCriar(long contratanteId, long prestadorId) {
        Optional<Conversa> existente = banco.conversas.stream()
                .filter(c -> c.contratanteId == contratanteId && c.prestadorId == prestadorId).findFirst();
        if (existente.isPresent()) return existente.get();
        Conversa c = new Conversa();
        c.id = banco.proximoId();
        c.contratanteId = contratanteId;
        c.prestadorId = prestadorId;
        banco.conversas.add(c);
        return c;
    }

    public IdDTO abrirComPrestador(Usuario eu, long prestadorId) {
        Usuario prestador = banco.usuario(prestadorId);
        if (prestador == null || !prestador.ehPrestador) throw new NaoEncontradoException("Prestador não encontrado.");
        if (prestador.id == eu.id) throw new RegraDeNegocioException("Você não pode conversar com você mesmo.");
        return new IdDTO(obterOuCriar(eu.id, prestadorId).id);
    }

    /** Mensagem automática do sistema (autor 0), já marcada como lida. */
    public void aviso(Conversa c, String texto) {
        adicionar(c, 0, texto, true);
    }

    /**
     * Lista de conversas do usuário.
     * area "contratar": só as conversas em que ele é o contratante.
     * area "prestacao": todas, com uma etiqueta dizendo em qual papel ele está.
     */
    public List<ConversaItemDTO> listar(Usuario eu, String area) {
        boolean prestacao = "prestacao".equals(area);
        return banco.conversas.stream()
                .filter(c -> c.contratanteId == eu.id || (prestacao && c.prestadorId == eu.id))
                .sorted(Comparator.comparing((Conversa c) -> ultimoInstante(c)).reversed())
                .map(c -> {
                    boolean souContratante = c.contratanteId == eu.id;
                    Usuario outro = banco.usuario(souContratante ? c.prestadorId : c.contratanteId);
                    String etiqueta = prestacao ? (souContratante ? "Como contratante" : "Como prestador") : "";
                    String pagina = souContratante ? "mensagens-cliente.html" : "mensagens-prestador.html";
                    return new ConversaItemDTO(c.id, outro.nome, Formatos.iniciais(outro.nome), outro.corFoto,
                            ultimaMensagem(c), naoLidas(c, eu), etiqueta, pagina);
                }).toList();
    }

    /** Abre a conversa e marca como lidas as mensagens da outra pessoa. */
    public ConversaDTO abrir(Usuario eu, long conversaId) {
        Conversa c = exigirParticipante(eu, conversaId);
        banco.mensagens.stream()
                .filter(m -> m.conversaId == c.id && m.autorId != eu.id && m.autorId != 0)
                .forEach(m -> m.lida = true);
        String paginaDaConversa = (c.contratanteId == eu.id ? "mensagens-cliente.html" : "mensagens-prestador.html") + "?id=" + c.id;
        banco.notificacoes.stream()
                .filter(n -> n.usuarioId == eu.id && n.link.equals(paginaDaConversa)).forEach(n -> n.lida = true);

        boolean souContratante = c.contratanteId == eu.id;
        Usuario outro = banco.usuario(souContratante ? c.prestadorId : c.contratanteId);
        String papel = souContratante ? String.join(", ", outro.categorias) : "Cliente";
        List<MensagemDTO> lista = banco.mensagens.stream()
                .filter(m -> m.conversaId == c.id)
                .sorted(Comparator.comparing((Mensagem m) -> m.instante))
                .map(m -> new MensagemDTO(m.id,
                        m.autorId == 0 ? "sistema" : (m.autorId == eu.id ? "minha" : "outro"),
                        m.texto, m.autorId == 0 ? "" : Formatos.diaMesHora(m.instante)))
                .toList();
        return new ConversaDTO(new PessoaDTO(outro.id, outro.nome, Formatos.iniciais(outro.nome), outro.corFoto, papel), lista);
    }

    public void enviar(Usuario eu, long conversaId, String texto) {
        Conversa c = exigirParticipante(eu, conversaId);
        if (Formatos.vazio(texto)) throw new RegraDeNegocioException("Digite uma mensagem.");
        if (texto.length() > 2000) throw new RegraDeNegocioException("A mensagem é muito longa (máximo de 2000 letras).");
        adicionar(c, eu.id, texto.strip(), false);

        // avisa a outra pessoa (um aviso só enquanto ela não ler)
        boolean souContratante = c.contratanteId == eu.id;
        long destinatario = souContratante ? c.prestadorId : c.contratanteId;
        String area = souContratante ? "prestacao" : "contratar";
        String link = (souContratante ? "mensagens-prestador.html" : "mensagens-cliente.html") + "?id=" + c.id;
        boolean jaAvisado = banco.notificacoes.stream()
                .anyMatch(n -> n.usuarioId == destinatario && n.link.equals(link) && !n.lida);
        if (!jaAvisado) notificacoes.criar(destinatario, area, "msg", eu.nome, "enviou uma mensagem", link);
    }

    // ------------------------------------------------------------------ internos

    private Conversa exigirParticipante(Usuario eu, long conversaId) {
        Conversa c = banco.conversa(conversaId);
        if (c == null) throw new NaoEncontradoException("Conversa não encontrada.");
        if (c.contratanteId != eu.id && c.prestadorId != eu.id) throw new ProibidoException("Esta conversa não é sua.");
        return c;
    }

    private void adicionar(Conversa c, long autorId, String texto, boolean lida) {
        Mensagem m = new Mensagem();
        m.id = banco.proximoId();
        m.conversaId = c.id;
        m.autorId = autorId;
        m.texto = texto;
        m.instante = LocalDateTime.now();
        m.lida = lida;
        banco.mensagens.add(m);
    }

    private LocalDateTime ultimoInstante(Conversa c) {
        return banco.mensagens.stream().filter(m -> m.conversaId == c.id)
                .map(m -> m.instante).max(Comparator.naturalOrder()).orElse(LocalDateTime.MIN);
    }

    private String ultimaMensagem(Conversa c) {
        String t = banco.mensagens.stream().filter(m -> m.conversaId == c.id)
                .max(Comparator.comparing((Mensagem m) -> m.instante)).map(m -> m.texto).orElse("");
        return t.length() > 34 ? t.substring(0, 34) + "…" : t;
    }

    private int naoLidas(Conversa c, Usuario eu) {
        return (int) banco.mensagens.stream()
                .filter(m -> m.conversaId == c.id && m.autorId != eu.id && m.autorId != 0 && !m.lida).count();
    }
}
