package br.fixforme.dados;

import br.fixforme.dados.Conexao;
import br.fixforme.dados.dao.AvaliacaoDAO;
import br.fixforme.dados.dao.CertificadoDAO;
import br.fixforme.dados.dao.ContratanteDAO;
import br.fixforme.dados.dao.ConversaDAO;
import br.fixforme.dados.dao.DenunciaDAO;
import br.fixforme.dados.dao.MensagemDAO;
import br.fixforme.dados.dao.MetricaDiariaDAO;
import br.fixforme.dados.dao.NotificacaoDAO;
import br.fixforme.dados.dao.PlanoDAO;
import br.fixforme.dados.dao.PrestadorDAO;
import br.fixforme.dados.dao.PrestadorTiposDAO;
import br.fixforme.dados.dao.ServicoDAO;
import br.fixforme.dados.dao.TipoServicoDAO;
import br.fixforme.comum.Catalogo;
import br.fixforme.modelo.Avaliacao;
import br.fixforme.modelo.Conversa;
import br.fixforme.modelo.Denuncia;
import br.fixforme.modelo.Mensagem;
import br.fixforme.modelo.Notificacao;
import br.fixforme.modelo.Plano;
import br.fixforme.modelo.Servico;
import br.fixforme.modelo.Usuario;
import br.fixforme.comum.Excecoes.ErroDeBancoException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Liga o Banco aos DAOs:
 *
 *   regras (pacote servico)  ->  Banco (listas em memória)  ->  Persistencia  ->  DAOs (pacote dados.dao)  ->  MySQL
 *
 * Também cria as tabelas (schema.sql) e transforma os erros de SQL em ErroDeBancoException,
 * que o TratadorDeErros mostra na tela.
 */
class Persistencia {

    private final ContratanteDAO contratantes = new ContratanteDAO();
    private final PrestadorDAO prestadores = new PrestadorDAO();
    private final PlanoDAO planos = new PlanoDAO();
    private final TipoServicoDAO tipos = new TipoServicoDAO();
    private final PrestadorTiposDAO prestadorTipos = new PrestadorTiposDAO();
    private final CertificadoDAO certificados = new CertificadoDAO();
    private final MetricaDiariaDAO metricas = new MetricaDiariaDAO();
    private final ConversaDAO conversas = new ConversaDAO();
    private final MensagemDAO mensagens = new MensagemDAO();
    private final ServicoDAO servicos = new ServicoDAO();
    private final AvaliacaoDAO avaliacoes = new AvaliacaoDAO();
    private final NotificacaoDAO notificacoes = new NotificacaoDAO();
    private final DenunciaDAO denuncias = new DenunciaDAO();

    /** Nome da categoria -> id em TipoServico (preenchido em criarTabelas). */
    private final Map<String, Integer> idDoTipo = new HashMap<>();

    private interface Comando { void rodar() throws SQLException; }

    private static void sql(Comando c) {
        try {
            c.rodar();
        } catch (SQLException e) {
            throw new ErroDeBancoException(e);
        }
    }

    // ================================================================ início

    /** Roda o schema.sql (só cria o que falta) e garante as linhas fixas de Plano e TipoServico. */
    void criarTabelas() {
        sql(() -> {
            try (Connection conn = Conexao.getConnection(); Statement st = conn.createStatement()) {
                // tira os comentários "-- ..." antes de separar os comandos pelo ";"
                for (String comando : lerSchema().replaceAll("--[^\n]*", "").split(";")) {
                    if (!comando.isBlank()) st.execute(comando);
                }
            }
            if (planos.contar() == 0) {
                for (Plano p : Plano.values()) planos.inserir(p);
            }
            idDoTipo.putAll(tipos.listarTodos());
            for (String nome : Catalogo.CATEGORIAS) {
                if (idDoTipo.containsKey(nome)) continue;
                int id = idDoTipo.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
                tipos.inserir(id, nome);
                idDoTipo.put(nome, id);
            }
        });
    }

    private static String lerSchema() {
        try (InputStream in = Persistencia.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new IllegalStateException("schema.sql não encontrado em src/main/resources.");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    boolean vazio() {
        boolean[] vazio = new boolean[1];
        sql(() -> vazio[0] = contratantes.listarTodos().isEmpty());
        return vazio[0];
    }

    /** Lê todas as tabelas para as listas do Banco. Devolve o maior id, para o Banco continuar a contagem. */
    long carregar(Banco b) {
        sql(() -> {
            b.usuarios.addAll(contratantes.listarTodos());
            prestadores.carregarEm(b.usuarios);
            prestadorTipos.carregarEm(b.usuarios);
            certificados.carregarEm(b.usuarios);
            b.servicos.addAll(servicos.listarTodos());
            b.conversas.addAll(conversas.listarTodos());
            b.mensagens.addAll(mensagens.listarTodos());
            b.avaliacoes.addAll(avaliacoes.listarTodos());
            b.notificacoes.addAll(notificacoes.listarTodos());
            b.denuncias.addAll(denuncias.listarTodos());
            metricas.carregarEm(b::metrica);
        });
        long maior = 0;
        for (Usuario x : b.usuarios) maior = Math.max(maior, x.id);
        for (Servico x : b.servicos) maior = Math.max(maior, x.id);
        for (Conversa x : b.conversas) maior = Math.max(maior, x.id);
        for (Mensagem x : b.mensagens) maior = Math.max(maior, x.id);
        for (Avaliacao x : b.avaliacoes) maior = Math.max(maior, x.id);
        for (Notificacao x : b.notificacoes) maior = Math.max(maior, x.id);
        for (Denuncia x : b.denuncias) maior = Math.max(maior, x.id);
        return maior;
    }

    /** Primeira execução: grava os dados de exemplo criados pelo Banco.semear(). A ordem respeita as chaves estrangeiras. */
    void gravarTudo(Banco b) {
        b.usuarios.forEach(this::inserir);
        b.conversas.forEach(this::inserir);
        b.servicos.forEach(this::inserir);
        b.mensagens.forEach(this::inserir);
        b.avaliacoes.forEach(this::inserir);
        b.notificacoes.forEach(this::inserir);
        b.denuncias.forEach(this::inserir);
        LocalDate hoje = LocalDate.now();
        b.metricas.forEach((id, m) -> {
            for (int i = 0; i < 30; i++) salvarMetrica(id, m.acessos[i], m.aparicoes[i], hoje.minusDays(29 - i));
        });
    }

    // ================================================================ gravações (chamadas pelo Banco)

    void inserir(Usuario u) {
        sql(() -> {
            contratantes.inserir(u);
            if (!u.ehPrestador) return;
            prestadores.inserir(u);
            gravarCategorias(u);
            for (String arquivo : u.certificados) certificados.inserir(u.id, arquivo);
        });
    }

    void atualizar(Usuario u) {
        sql(() -> {
            contratantes.alterar(u);
            if (!u.ehPrestador) return;
            if (prestadores.alterar(u) == 0) prestadores.inserir(u);   // acabou de virar prestador
            gravarCategorias(u);
        });
    }

    private void gravarCategorias(Usuario u) throws SQLException {
        prestadorTipos.removerDoPrestador(u.id);
        for (String categoria : u.categorias) prestadorTipos.inserir(idDoTipo.get(categoria), u.id);
    }

    void inserir(Servico s) { sql(() -> servicos.inserir(s)); }
    void atualizar(Servico s) { sql(() -> servicos.alterar(s)); }
    void inserir(Conversa c) { sql(() -> conversas.inserir(c)); }
    void inserir(Mensagem m) { sql(() -> mensagens.inserir(m)); }
    void atualizar(Mensagem m) { sql(() -> mensagens.alterar(m)); }
    void inserir(Avaliacao a) { sql(() -> avaliacoes.inserir(a)); }
    void inserir(Notificacao n) { sql(() -> notificacoes.inserir(n)); }
    void atualizar(Notificacao n) { sql(() -> notificacoes.alterar(n)); }
    void inserir(Denuncia d) { sql(() -> denuncias.inserir(d)); }

    void salvarMetrica(long prestadorId, int acessos, int aparicoes, LocalDate dia) {
        sql(() -> metricas.salvar(prestadorId, acessos, aparicoes, dia));
    }
}
