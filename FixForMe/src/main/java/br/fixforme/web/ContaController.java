package br.fixforme.web;

import br.fixforme.modelo.Usuario;
import br.fixforme.servico.ContaService;
import br.fixforme.dto.Dto.AtualizarContaReq;
import br.fixforme.dto.Dto.CadastroContratanteReq;
import br.fixforme.dto.Dto.CadastroPrestadorReq;
import br.fixforme.dto.Dto.LoginReq;
import br.fixforme.dto.Dto.MinhaContaDTO;
import br.fixforme.dto.Dto.SessaoDTO;
import br.fixforme.dto.Dto.TornarSePrestadorReq;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login, cadastros e dados da conta. Controllers só recebem a requisição, chamam o serviço
 * (onde ficam as regras) e devolvem o resultado.
 * Telas: login, cadastro-cliente, cadastro-prestador, tornar-se-prestador, cliente-perfil e o cabeçalho de todas.
 */
@RestController
@RequestMapping("/api")
public class ContaController {

    private final ContaService contas;
    private final Autenticacao auth;

    public ContaController(ContaService contas, Autenticacao auth) {
        this.contas = contas;
        this.auth = auth;
    }

    /** Cabeçalho de todas as telas: quem está logado (ou logado=false). Nunca dá erro por falta de login. */
    @GetMapping("/sessao")
    public SessaoDTO sessao(HttpSession sessao) {
        return contas.sessao(auth.talvez(sessao));
    }

    @PostMapping("/sessao/entrar")
    public SessaoDTO entrar(@RequestBody LoginReq r, HttpSession sessao) {
        Usuario u = contas.entrar(r.email(), r.senha());
        auth.entrar(sessao, u);
        return contas.sessao(u);
    }

    @PostMapping("/sessao/sair")
    public void sair(HttpSession sessao) {
        auth.sair(sessao);
    }

    @PostMapping("/contas")
    public SessaoDTO cadastrarContratante(@RequestBody CadastroContratanteReq r, HttpSession sessao) {
        Usuario u = contas.cadastrarContratante(r);
        auth.entrar(sessao, u);              // já entra logado depois de cadastrar
        return contas.sessao(u);
    }

    @PostMapping("/contas/prestador")
    public SessaoDTO cadastrarPrestador(@RequestBody CadastroPrestadorReq r, HttpSession sessao) {
        Usuario u = contas.cadastrarPrestador(r);
        auth.entrar(sessao, u);
        return contas.sessao(u);
    }

    @PostMapping("/conta/tornar-se-prestador")
    public SessaoDTO tornarSePrestador(@RequestBody TornarSePrestadorReq r, HttpSession sessao) {
        Usuario u = auth.exigir(sessao);
        contas.tornarSePrestador(u, r);
        return contas.sessao(u);
    }

    @GetMapping("/conta")
    public MinhaContaDTO minhaConta(HttpSession sessao) {
        return contas.minhaConta(auth.exigir(sessao));
    }

    @PutMapping("/conta")
    public void atualizarConta(@RequestBody AtualizarContaReq r, HttpSession sessao) {
        contas.atualizarConta(auth.exigir(sessao), r);
    }
}
