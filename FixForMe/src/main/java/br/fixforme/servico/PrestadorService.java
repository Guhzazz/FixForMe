package br.fixforme.servico;

import br.fixforme.comum.Catalogo;
import br.fixforme.comum.Excecoes.NaoEncontradoException;
import br.fixforme.comum.Excecoes.ProibidoException;
import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Plano;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.AtualizarPerfilPrestadorReq;
import br.fixforme.web.Dto.ContratanteDTO;
import br.fixforme.web.Dto.MetricasDTO;
import br.fixforme.web.Dto.PerfilPrestadorDTO;
import br.fixforme.web.Dto.PerfilPublicoDTO;
import br.fixforme.web.Dto.PessoaDTO;
import br.fixforme.web.Dto.PlanoDTO;
import br.fixforme.web.Dto.PlanosDTO;
import br.fixforme.web.Dto.PrestadorResumoDTO;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;

/** Busca de prestadores, perfis, planos e métricas. */
@Service
public class PrestadorService {

    /** Abaixo desta nota o plano deixa de dar vantagem na busca ("nota muito baixa reduz a visibilidade"). */
    static final double NOTA_MINIMA_PARA_PLANO = 3.0;

    /**
     * Tudo que o usuário pode escolher na tela de busca. Campos vazios (null) = sem filtro.
     * "quemBusca" é o id de quem está pesquisando: ele nunca aparece nos próprios resultados.
     */
    public record FiltroBusca(String cidade, List<String> categorias, Double notaMinima, String nome, String ordem,
                              long quemBusca) {}

    private final Banco banco;
    private final ReputacaoService reputacao;
    private final ContaService contas;

    public PrestadorService(Banco banco, ReputacaoService reputacao, ContaService contas) {
        this.banco = banco;
        this.reputacao = reputacao;
        this.contas = contas;
    }

    // ================================================================ busca

    /** Prestadores com perfil ativo que atendem ao filtro, já na ordem pedida. */
    public List<PrestadorResumoDTO> buscar(FiltroBusca f) {
        if (f.notaMinima() != null && (f.notaMinima() < 0 || f.notaMinima() > 5)) {
            throw new RegraDeNegocioException("A nota mínima deve estar entre 0 e 5.");
        }
        if (!Set.of("relevancia", "maior-nota", "mais-concluidos").contains(f.ordem())) {
            throw new RegraDeNegocioException("Ordem inválida: " + f.ordem());
        }

        List<Usuario> achados = banco.usuarios.stream()
                .filter(u -> u.ehPrestador && u.perfilAtivo)            // perfil desativado não aparece
                .filter(u -> u.id != f.quemBusca())                      // o prestador não se vê na busca
                .filter(u -> f.cidade() == null || f.cidade().isBlank()
                        || Formatos.normalizar(u.cidadeAtuacao).contains(Formatos.normalizar(f.cidade())))
                .filter(u -> f.categorias() == null || f.categorias().isEmpty()
                        || u.categorias.stream().anyMatch(c -> f.categorias().stream()
                                .anyMatch(x -> Formatos.normalizar(x).equals(Formatos.normalizar(c)))))
                .filter(u -> f.notaMinima() == null || reputacao.notaComoPrestador(u) >= f.notaMinima())
                .filter(u -> f.nome() == null || f.nome().isBlank()
                        || Formatos.normalizar(u.nome).contains(Formatos.normalizar(f.nome())))
                .sorted(comparador(f.ordem()))
                .toList();

        achados.forEach(u -> banco.contarAparicao(u.id));     // conta uma aparição na busca (métricas)

        return achados.stream().map(u -> new PrestadorResumoDTO(u.id, u.nome, String.join(", ", u.categorias),
                reputacao.notaComoPrestador(u), reputacao.servicosConcluidos(u), u.plano.rotulo(), u.cidadeAtuacao,
                Formatos.iniciais(u.nome), u.corFoto)).toList();
    }

    private Comparator<Usuario> comparador(String ordem) {
        Comparator<Usuario> porNota = Comparator.comparingDouble(reputacao::notaComoPrestador).reversed();
        Comparator<Usuario> porConcluidos = Comparator.comparingInt(reputacao::servicosConcluidos).reversed();
        return switch (ordem) {
            case "maior-nota" -> porNota.thenComparing(porConcluidos);
            case "mais-concluidos" -> porConcluidos.thenComparing(porNota);
            default -> Comparator.comparingDouble(this::relevancia).reversed().thenComparing(u -> u.nome);
        };
    }

    /**
     * Pontuação de relevância (pesos de exemplo; ajuste conforme a regra da disciplina):
     * a nota pesa mais, depois o plano e por fim os serviços concluídos.
     * Com nota abaixo de 3,0 o plano é ignorado.
     */
    double relevancia(Usuario u) {
        double nota = reputacao.notaComoPrestador(u);
        double pesoDoPlano = nota >= NOTA_MINIMA_PARA_PLANO ? u.plano.peso() : 0;
        double concluidos = Math.min(reputacao.servicosConcluidos(u), 100);
        return nota * 10 + pesoDoPlano * 4 + concluidos / 10.0;
    }

    /** Cidades que têm pelo menos um prestador ativo (sugestões do campo de cidade). */
    public Set<String> cidades() {
        Set<String> cidades = new TreeSet<>();
        banco.usuarios.stream().filter(u -> u.ehPrestador && u.perfilAtivo).forEach(u -> cidades.add(u.cidadeAtuacao));
        return cidades;
    }

    public List<String> categorias() { return Catalogo.CATEGORIAS; }

    // ================================================================ perfis

    /** Perfil que o contratante vê. Cada acesso de outra pessoa conta nas métricas do prestador. */
    public PerfilPublicoDTO perfilPublico(Usuario eu, long id) {
        Usuario p = banco.usuario(id);
        if (p == null || !p.ehPrestador || (!p.perfilAtivo && p.id != eu.id)) {
            throw new NaoEncontradoException("Este prestador não está disponível no momento.");
        }
        if (p.id != eu.id) banco.contarAcesso(p.id);
        return new PerfilPublicoDTO(p.id, p.nome, Formatos.iniciais(p.nome), p.corFoto, p.categorias, p.plano.rotulo(),
                p.cidadeAtuacao, reputacao.notaComoPrestador(p), reputacao.qtdComoPrestador(p),
                reputacao.servicosConcluidos(p), p.descricao, p.certificados, reputacao.comentarios(p.id, true));
    }

    /** Dados curtos de qualquer pessoa (denúncia, avaliação, chat). */
    public PessoaDTO pessoa(long id) {
        Usuario u = contas.exigir(id);
        return new PessoaDTO(u.id, u.nome, Formatos.iniciais(u.nome), u.corFoto, String.join(", ", u.categorias));
    }

    /** Perfil de um contratante, visível só para prestadores. */
    public ContratanteDTO contratante(long id) {
        Usuario u = contas.exigir(id);
        return new ContratanteDTO(u.id, u.nome, Formatos.iniciais(u.nome), u.corFoto,
                reputacao.notaComoContratante(u), reputacao.qtdComoContratante(u),
                reputacao.servicosContratados(u), reputacao.comentarios(u.id, false));
    }

    /** Tela "Meu perfil público" do prestador: dados, status, cidade e as DUAS reputações. */
    public PerfilPrestadorDTO perfilDoPrestador(Usuario eu) {
        return new PerfilPrestadorDTO(eu.nome, eu.email, eu.telefone, Formatos.iniciais(eu.nome), eu.corFoto,
                eu.categorias, eu.descricao, eu.perfilAtivo, eu.cidadeAtuacao, eu.certificados,
                reputacao.notaComoPrestador(eu), reputacao.qtdComoPrestador(eu), reputacao.servicosConcluidos(eu),
                reputacao.notaComoContratante(eu), reputacao.qtdComoContratante(eu), reputacao.servicosContratados(eu),
                reputacao.comentarios(eu.id, true), reputacao.comentarios(eu.id, false));
    }

    public void atualizarPerfil(Usuario eu, AtualizarPerfilPrestadorReq r) {
        contas.validarDadosBasicos(r.nome(), r.email(), r.telefone(), eu);
        if (r.categoria() == null || r.categoria().isEmpty()) throw new RegraDeNegocioException("Escolha pelo menos uma categoria.");
        if (!Catalogo.CATEGORIAS.containsAll(r.categoria())) throw new RegraDeNegocioException("Categoria inválida.");
        if (Formatos.vazio(r.cidade())) throw new RegraDeNegocioException("Informe a cidade onde você trabalha.");
        if (!"Ativo".equals(r.status()) && !"Inativo".equals(r.status())) throw new RegraDeNegocioException("Status inválido.");
        if (r.descricao() != null && r.descricao().length() > 2000) throw new RegraDeNegocioException("A descrição é muito longa.");

        eu.nome = r.nome().strip();
        eu.email = r.email().strip();
        eu.telefone = r.telefone().strip();
        eu.categorias = new ArrayList<>(r.categoria());
        eu.descricao = r.descricao() == null ? "" : r.descricao().strip();
        eu.cidadeAtuacao = r.cidade().strip();
        eu.perfilAtivo = "Ativo".equals(r.status());
        banco.atualizar(eu);
    }

    // ================================================================ planos e métricas

    public PlanosDTO planos(Usuario eu) {
        List<PlanoDTO> lista = Arrays.stream(Plano.values())
                .map(p -> new PlanoDTO(p.name(), p.rotulo(), p.preco(), p.beneficios(), p == eu.plano)).toList();
        return new PlanosDTO(eu.plano.name(), lista);
    }

    /** Aqui não há pagamento: o protótipo só troca o plano. Na versão real, a troca vem depois da cobrança. */
    public void escolherPlano(Usuario eu, String codigo) {
        try {
            eu.plano = Plano.valueOf(codigo == null ? "" : codigo.toUpperCase());
            banco.atualizar(eu);
        } catch (IllegalArgumentException e) {
            throw new RegraDeNegocioException("Plano inválido.");
        }
    }

    public MetricasDTO metricas(Usuario eu) {
        if (!eu.ehPrestador) throw new ProibidoException("Área exclusiva de prestadores.");
        Banco.Metrica m = banco.metrica(eu.id);
        List<Integer> acessos = Arrays.stream(m.acessos).boxed().toList();
        List<Integer> aparicoes = Arrays.stream(m.aparicoes).boxed().toList();
        return new MetricasDTO(eu.plano.rotulo(), eu.plano.metricasDetalhadas(),
                acessos.stream().mapToInt(Integer::intValue).sum(), aparicoes.stream().mapToInt(Integer::intValue).sum(),
                acessos, aparicoes);
    }
}
