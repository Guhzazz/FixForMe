package br.fixforme.web;

import br.fixforme.servico.DenunciaService;
import br.fixforme.servico.ServicoService;
import br.fixforme.web.Dto.AvaliarPaginaDTO;
import br.fixforme.web.Dto.DenunciaReq;
import br.fixforme.web.Dto.EnviarAvaliacaoReq;
import br.fixforme.web.Dto.IdDTO;
import br.fixforme.web.Dto.MeusServicosDTO;
import br.fixforme.web.Dto.MotivoReq;
import br.fixforme.web.Dto.NovoPedidoReq;
import br.fixforme.web.Dto.RecebidosDTO;
import br.fixforme.web.Dto.ServicoDetalheDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pedidos de serviço, avaliações e denúncias.
 * Telas: novo-pedido, cliente-servicos, cliente-servico-detalhe, prestador-pedidos,
 * prestador-servico-detalhe, avaliar-prestador, avaliar-cliente, denunciar, prestador-denunciar.
 */
@RestController
@RequestMapping("/api")
public class ServicoController {

    private final ServicoService servicos;
    private final DenunciaService denuncias;
    private final Autenticacao auth;

    public ServicoController(ServicoService servicos, DenunciaService denuncias, Autenticacao auth) {
        this.servicos = servicos;
        this.denuncias = denuncias;
        this.auth = auth;
    }

    @PostMapping("/servicos")
    public IdDTO criar(@RequestBody NovoPedidoReq r, HttpSession sessao) {
        return servicos.criar(auth.exigir(sessao), r);
    }

    /** Serviços que EU contratei (qualquer pessoa, prestador ou não). */
    @GetMapping("/servicos/meus")
    public MeusServicosDTO meus(HttpSession sessao) {
        return servicos.meus(auth.exigir(sessao));
    }

    /** Pedidos que EU recebi como prestador. */
    @GetMapping("/servicos/recebidos")
    public RecebidosDTO recebidos(HttpSession sessao) {
        return servicos.recebidos(auth.exigirPrestador(sessao));
    }

    @GetMapping("/servicos/{id}")
    public ServicoDetalheDTO detalhe(@PathVariable("id") long id, HttpSession sessao) {
        return servicos.detalhe(auth.exigir(sessao), id);
    }

    @PostMapping("/servicos/{id}/aceitar")
    public void aceitar(@PathVariable("id") long id, HttpSession sessao) {
        servicos.aceitar(auth.exigirPrestador(sessao), id);
    }

    @PostMapping("/servicos/{id}/recusar")
    public void recusar(@PathVariable("id") long id, @RequestBody MotivoReq r, HttpSession sessao) {
        servicos.recusar(auth.exigirPrestador(sessao), id, r);
    }

    @PostMapping("/servicos/{id}/cancelar")
    public void cancelar(@PathVariable("id") long id, @RequestBody MotivoReq r, HttpSession sessao) {
        servicos.cancelar(auth.exigir(sessao), id, r);
    }

    @PostMapping("/servicos/{id}/concluir")
    public void concluir(@PathVariable("id") long id, HttpSession sessao) {
        servicos.concluir(auth.exigir(sessao), id);
    }

    @GetMapping("/servicos/{id}/avaliacao")
    public AvaliarPaginaDTO paginaDeAvaliacao(@PathVariable("id") long id, HttpSession sessao) {
        return servicos.paginaDeAvaliacao(auth.exigir(sessao), id);
    }

    @PostMapping("/servicos/{id}/avaliacao")
    public void avaliar(@PathVariable("id") long id, @RequestBody EnviarAvaliacaoReq r, HttpSession sessao) {
        servicos.avaliar(auth.exigir(sessao), id, r);
    }

    @PostMapping("/denuncias")
    public void denunciar(@RequestBody DenunciaReq r, HttpSession sessao) {
        denuncias.denunciar(auth.exigir(sessao), r);
    }
}
