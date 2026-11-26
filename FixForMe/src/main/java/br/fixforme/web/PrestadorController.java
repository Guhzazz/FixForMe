package br.fixforme.web;

import br.fixforme.modelo.Usuario;
import br.fixforme.servico.PrestadorService;
import br.fixforme.servico.PrestadorService.FiltroBusca;
import br.fixforme.web.Dto.AtualizarPerfilPrestadorReq;
import br.fixforme.web.Dto.ContratanteDTO;
import br.fixforme.web.Dto.EscolherPlanoReq;
import br.fixforme.web.Dto.MetricasDTO;
import br.fixforme.web.Dto.PerfilPrestadorDTO;
import br.fixforme.web.Dto.PerfilPublicoDTO;
import br.fixforme.web.Dto.PessoaDTO;
import br.fixforme.web.Dto.PlanosDTO;
import br.fixforme.web.Dto.PrestadorResumoDTO;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Busca, perfis, planos e métricas.
 * Telas: cliente-inicio, prestador-perfil-publico, prestador-ver-cliente, prestador-editar-perfil,
 * prestador-planos, prestador-metricas, e os dados curtos de pessoas usados em avaliar/denunciar.
 */
@RestController
@RequestMapping("/api")
public class PrestadorController {

    private final PrestadorService prestadores;
    private final Autenticacao auth;

    public PrestadorController(PrestadorService prestadores, Autenticacao auth) {
        this.prestadores = prestadores;
        this.auth = auth;
    }

    /** GET /api/prestadores?cidade=Maringá&categoria=Pintor&categoria=Pedreiro&notaMin=4&q=lu&ordem=maior-nota */
    @GetMapping("/prestadores")
    public List<PrestadorResumoDTO> buscar(
            @RequestParam(name = "cidade", required = false) String cidade,
            @RequestParam(name = "categoria", required = false) List<String> categorias,
            @RequestParam(name = "notaMin", required = false) Double notaMinima,
            @RequestParam(name = "q", required = false) String nome,
            @RequestParam(name = "ordem", defaultValue = "relevancia") String ordem,
            HttpSession sessao) {
        var eu = auth.exigir(sessao);
        return prestadores.buscar(new FiltroBusca(cidade, categorias, notaMinima, nome, ordem, eu.id));
    }

    /** Pública: o cadastro de prestador também usa estas sugestões, antes de existir login. */
    @GetMapping("/cidades")
    public Set<String> cidades() {
        return prestadores.cidades();
    }

    @GetMapping("/categorias")
    public List<String> categorias() {
        return prestadores.categorias();
    }

    @GetMapping("/prestadores/{id}")
    public PerfilPublicoDTO perfilPublico(@PathVariable("id") long id, HttpSession sessao) {
        return prestadores.perfilPublico(auth.exigir(sessao), id);
    }

    @GetMapping("/pessoas/{id}")
    public PessoaDTO pessoa(@PathVariable("id") long id, HttpSession sessao) {
        auth.exigir(sessao);
        return prestadores.pessoa(id);
    }

    /** Perfil de contratante: só prestadores podem ver. */
    @GetMapping("/contratantes/{id}")
    public ContratanteDTO contratante(@PathVariable("id") long id, HttpSession sessao) {
        auth.exigirPrestador(sessao);
        return prestadores.contratante(id);
    }

    @GetMapping("/prestador/perfil")
    public PerfilPrestadorDTO meuPerfil(HttpSession sessao) {
        return prestadores.perfilDoPrestador(auth.exigirPrestador(sessao));
    }

    @PutMapping("/prestador/perfil")
    public void salvarPerfil(@RequestBody AtualizarPerfilPrestadorReq r, HttpSession sessao) {
        prestadores.atualizarPerfil(auth.exigirPrestador(sessao), r);
    }

    @GetMapping("/prestador/planos")
    public PlanosDTO planos(HttpSession sessao) {
        return prestadores.planos(auth.exigirPrestador(sessao));
    }

    @PostMapping("/prestador/plano")
    public void escolherPlano(@RequestBody EscolherPlanoReq r, HttpSession sessao) {
        Usuario eu = auth.exigirPrestador(sessao);
        prestadores.escolherPlano(eu, r.plano());
    }

    @GetMapping("/prestador/metricas")
    public MetricasDTO metricas(HttpSession sessao) {
        return prestadores.metricas(auth.exigirPrestador(sessao));
    }
}
