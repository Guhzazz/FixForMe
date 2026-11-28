package br.fixforme.dados;

import br.fixforme.modelo.Avaliacao;
import br.fixforme.modelo.Conversa;
import br.fixforme.modelo.Denuncia;
import br.fixforme.modelo.Mensagem;
import br.fixforme.modelo.Notificacao;
import br.fixforme.modelo.Servico;
import br.fixforme.modelo.Usuario;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

/**
 * Os dados que as regras usam. As listas ficam em memória (as consultas são rápidas e as regras
 * ficam simples), mas tudo é gravado no MySQL pela Persistencia (que usa os DAOs):
 *  - ao iniciar, as listas são lidas do banco; se o banco estiver vazio, os dados de exemplo
 *    (classe DadosDeExemplo) são criados e gravados uma única vez;
 *  - toda mudança passa pelos métodos inserir/atualizar abaixo, que gravam na hora.
 * Para recomeçar do zero, apague o banco: DROP DATABASE fixforme;
 *
 * Regra para quem mexer nas regras: depois de alterar um objeto, chame banco.atualizar(objeto);
 * para criar, use banco.inserir(objeto) (nunca lista.add direto, senão não vai para o MySQL).
 */
@Component
public class Banco {

    public final List<Usuario> usuarios = new CopyOnWriteArrayList<>();
    public final List<Servico> servicos = new CopyOnWriteArrayList<>();
    public final List<Avaliacao> avaliacoes = new CopyOnWriteArrayList<>();
    public final List<Conversa> conversas = new CopyOnWriteArrayList<>();
    public final List<Mensagem> mensagens = new CopyOnWriteArrayList<>();
    public final List<Notificacao> notificacoes = new CopyOnWriteArrayList<>();
    public final List<Denuncia> denuncias = new CopyOnWriteArrayList<>();

    /** Acessos ao perfil e aparições em buscas nos últimos 30 dias (a última posição é hoje). */
    public static class Metrica {
        public final int[] acessos = new int[30];
        public final int[] aparicoes = new int[30];
    }

    public final Map<Long, Metrica> metricas = new ConcurrentHashMap<>();

    private final AtomicLong sequencia = new AtomicLong(1000);

    private final Persistencia bd = new Persistencia();

    public Banco() {
        bd.criarTabelas();
        if (bd.vazio()) {
            DadosDeExemplo.semear(this);
            bd.gravarTudo(this);
        } else {
            sequencia.set(Math.max(1000, bd.carregar(this)));
        }
    }

    public long proximoId() { return sequencia.incrementAndGet(); }

    // ---------------------------------------------------------------- gravações (memória + MySQL)

    public void inserir(Usuario u) { bd.inserir(u); usuarios.add(u); }
    public void atualizar(Usuario u) { bd.atualizar(u); }

    public void inserir(Servico s) { bd.inserir(s); servicos.add(s); }
    public void atualizar(Servico s) { bd.atualizar(s); }

    public void inserir(Conversa c) { bd.inserir(c); conversas.add(c); }

    public void inserir(Mensagem m) { bd.inserir(m); mensagens.add(m); }
    public void atualizar(Mensagem m) { bd.atualizar(m); }

    public void inserir(Avaliacao a) { bd.inserir(a); avaliacoes.add(a); }

    public void inserir(Notificacao n) { bd.inserir(n); notificacoes.add(n); }
    public void atualizar(Notificacao n) { bd.atualizar(n); }

    public void inserir(Denuncia d) { bd.inserir(d); denuncias.add(d); }

    /** +1 acesso ao perfil hoje. */
    public void contarAcesso(long prestadorId) {
        Metrica m = metrica(prestadorId);
        m.acessos[29]++;
        bd.salvarMetrica(prestadorId, m.acessos[29], m.aparicoes[29], java.time.LocalDate.now());
    }

    /** +1 aparição na busca hoje. */
    public void contarAparicao(long prestadorId) {
        Metrica m = metrica(prestadorId);
        m.aparicoes[29]++;
        bd.salvarMetrica(prestadorId, m.acessos[29], m.aparicoes[29], java.time.LocalDate.now());
    }

    public Usuario usuario(long id) {
        return usuarios.stream().filter(u -> u.id == id).findFirst().orElse(null);
    }

    public Usuario usuarioPorEmail(String email) {
        if (email == null) return null;
        return usuarios.stream().filter(u -> u.email.equalsIgnoreCase(email.trim())).findFirst().orElse(null);
    }

    public Servico servico(long id) {
        return servicos.stream().filter(s -> s.id == id).findFirst().orElse(null);
    }

    public Conversa conversa(long id) {
        return conversas.stream().filter(c -> c.id == id).findFirst().orElse(null);
    }

    public Metrica metrica(long prestadorId) {
        return metricas.computeIfAbsent(prestadorId, id -> new Metrica());
    }
}
