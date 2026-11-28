package br.fixforme.web;

import br.fixforme.servico.ConversaService;
import br.fixforme.servico.NotificacaoService;
import br.fixforme.dto.Dto.AbrirConversaReq;
import br.fixforme.dto.Dto.ConversaDTO;
import br.fixforme.dto.Dto.ConversaItemDTO;
import br.fixforme.dto.Dto.EnviarMensagemReq;
import br.fixforme.dto.Dto.IdDTO;
import br.fixforme.dto.Dto.NotificacaoDTO;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Chat e notificações. Telas: mensagens-cliente, mensagens-prestador, notificacoes-cliente, notificacoes-prestador. */
@RestController
@RequestMapping("/api")
public class ConversaController {

    private final ConversaService conversas;
    private final NotificacaoService notificacoes;
    private final Autenticacao auth;

    public ConversaController(ConversaService conversas, NotificacaoService notificacoes, Autenticacao auth) {
        this.conversas = conversas;
        this.notificacoes = notificacoes;
        this.auth = auth;
    }

    /** GET /api/conversas?area=contratar  (ou area=prestacao, só para prestadores) */
    @GetMapping("/conversas")
    public List<ConversaItemDTO> listar(@RequestParam(name = "area", defaultValue = "contratar") String area, HttpSession sessao) {
        var eu = "prestacao".equals(area) ? auth.exigirPrestador(sessao) : auth.exigir(sessao);
        return conversas.listar(eu, area);
    }

    /** Abre (ou cria) a conversa com um prestador: botão "Enviar mensagem" do perfil. */
    @PostMapping("/conversas")
    public IdDTO abrir(@RequestBody AbrirConversaReq r, HttpSession sessao) {
        return conversas.abrirComPrestador(auth.exigir(sessao), r.prestadorId());
    }

    @GetMapping("/conversas/{id}")
    public ConversaDTO conversa(@PathVariable("id") long id, HttpSession sessao) {
        return conversas.abrir(auth.exigir(sessao), id);
    }

    @PostMapping("/conversas/{id}/mensagens")
    public void enviar(@PathVariable("id") long id, @RequestBody EnviarMensagemReq r, HttpSession sessao) {
        conversas.enviar(auth.exigir(sessao), id, r.texto());
    }

    @GetMapping("/notificacoes")
    public List<NotificacaoDTO> notificacoes(@RequestParam(name = "area", defaultValue = "contratar") String area, HttpSession sessao) {
        var eu = "prestacao".equals(area) ? auth.exigirPrestador(sessao) : auth.exigir(sessao);
        return notificacoes.listar(eu, area);
    }

    @PostMapping("/notificacoes/{id}/lida")
    public void marcarLida(@PathVariable("id") long id, HttpSession sessao) {
        notificacoes.marcarLida(auth.exigir(sessao), id);
    }
}
