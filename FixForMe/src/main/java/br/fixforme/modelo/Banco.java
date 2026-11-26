package br.fixforme.modelo;

import java.time.LocalDateTime;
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
 *    (método semear) são criados e gravados uma única vez;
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
            semear();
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

    // =====================================================================
    //  DADOS DE EXEMPLO (os mesmos personagens das telas do protótipo)
    //  Todas as contas usam a senha 12345678.
    //  Contratante: danteco@gmail.com (João Dantas)
    //  Prestador:   cleber@gmail.com  (Cleber Santana, que também contrata)
    // =====================================================================
    private void semear() {
        LocalDateTime agora = LocalDateTime.now();

        // ---- contratantes
        Usuario joao = contratante("João Dantas", "danteco@gmail.com", "(44) 99999-0000", "ph5", 4.8, 3);
        Usuario paula = contratante("Paula Ribeiro", "paula@exemplo.com", "(44) 97777-1111", "ph4", 4.6, 5);
        Usuario pedro = contratante("Pedro Alberto", "pedro@exemplo.com", "(44) 97777-2222", "ph1", 4.8, 6);
        Usuario everson = contratante("Everson Lima", "everson@exemplo.com", "(44) 97777-3333", "ph2", 4.5, 2);
        Usuario ednilson = contratante("Ednilson Costa", "ednilson@exemplo.com", "(44) 97777-4444", "ph2", 4.4, 4);
        Usuario rodrigo = contratante("Rodrigo Alves", "rodrigo@exemplo.com", "(44) 97777-5555", "ph6", 4.5, 2);

        // ---- prestadores (nome, e-mail, cor, categoria, plano, cidade, nota, qtd de notas, concluídos, ativo)
        Usuario cleber = prestador("Cleber Santana", "cleber@gmail.com", "(44) 98888-0000", "ph3", "Pintor", Plano.PRATA,
                "Maringá - PR", 4.5, 20, 87, true);
        cleber.descricao = "Pintor com 8 anos de experiência em pintura residencial e comercial: paredes, tetos, portões e fachadas. "
                + "Trabalho com acabamento limpo e cumpro o que combino.";
        cleber.certificados.addAll(List.of("Certificado NR-35.pdf", "Curso de pintura profissional.pdf", "Portfólio de obras.jpg"));
        cleber.notaBaseContratante = 4.8;
        cleber.qtdBaseContratante = 3;
        Usuario lucas = prestador("Lucas Machado", "lucas@exemplo.com", "(44) 96666-1111", "ph1", "Encanador", Plano.OURO,
                "Maringá - PR", 4.9, 60, 132, true);
        Usuario michael = prestador("Michael Silva", "michael@exemplo.com", "(44) 96666-2222", "ph2", "Eletricista", Plano.PRATA,
                "Sarandi - PR", 4.5, 25, 41, true);
        Usuario mario = prestador("Mario Enrike", "mario@exemplo.com", "(44) 96666-3333", "ph6", "Pedreiro", Plano.BRONZE,
                "Maringá - PR", 4.2, 8, 12, true);
        Usuario rafael = prestador("Rafael Souza", "rafael@exemplo.com", "(44) 96666-4444", "ph4", "Marceneiro", Plano.GRATUITO,
                "Paiçandu - PR", 4.8, 30, 58, true);
        Usuario tiago = prestador("Tiago Pereira", "tiago@exemplo.com", "(44) 96666-5555", "ph5", "Eletricista", Plano.GRATUITO,
                "Maringá - PR", 4.0, 4, 7, true);
        // plano Ouro mas nota baixa: o plano não dá vantagem na busca
        prestador("Bruno Lima", "bruno@exemplo.com", "(44) 96666-6666", "ph3", "Pintor", Plano.OURO,
                "Maringá - PR", 2.6, 9, 20, true);
        // perfil desativado: não aparece na busca
        prestador("Débora Nunes", "debora@exemplo.com", "(44) 96666-7777", "ph4", "Pintor", Plano.GRATUITO,
                "Maringá - PR", 4.7, 12, 30, false);

        // ---- serviços do João (contratante)
        Servico ventilador = servico(joao, michael, Servico.Estado.EM_ANDAMENTO, agora.minusDays(9),
                "Instalar um ventilador de teto na sala. A fiação já está no ponto, falta fixar e conectar.",
                "Maringá - PR", "Rua das Flores, 120");
        ventilador.concluidoPeloPrestador = true;                 // falta só o João confirmar
        servico(joao, lucas, Servico.Estado.AGUARDANDO_ACEITE, agora.minusDays(1),
                "Vazamento do cano da pia. Está pingando embaixo da pia da cozinha.", "Maringá - PR", "Rua das Flores, 120");
        Servico pinturaParede = servico(joao, cleber, Servico.Estado.FINALIZADO, agora.minusDays(12),
                "Pintura de parede. Preciso pintar a parede da sala, com manchas de umidade.", "Maringá - PR", "Rua das Flores, 120");
        Servico rebocar = servico(joao, mario, Servico.Estado.FINALIZADO, agora.minusDays(30),
                "Rebocar parede. Parede do quintal com reboco soltando.", "Maringá - PR", "Rua das Flores, 120");
        rebocar.avaliadoPeloContratante = true;
        rebocar.avaliadoPeloPrestador = true;

        // ---- serviços recebidos pelo Cleber (prestador)
        servico(paula, cleber, Servico.Estado.AGUARDANDO_ACEITE, agora.minusMinutes(15),
                "Pintura de quarto. A pintura está gasta e suja, com manchas de umidade perto da janela.", "Maringá - PR", "Av. Colombo, 800");
        servico(everson, cleber, Servico.Estado.AGUARDANDO_ACEITE, agora.minusDays(1),
                "Pintura de fachada. Casa de dois andares, a tinta está descascando.", "Maringá - PR", "Rua Neo Alves Martins, 55");
        Servico portao = servico(pedro, cleber, Servico.Estado.EM_ANDAMENTO, agora.minusDays(6),
                "Pintar portão. Ele está enferrujado e com a tinta descascando.", "Maringá - PR", "Rua Souza Naves, 45");
        servico(ednilson, cleber, Servico.Estado.FINALIZADO, agora.minusDays(40),
                "Pintura de sala. Sala e corredor, duas demãos.", "Maringá - PR", "Rua Joubert de Carvalho, 300")
                .avaliadoPeloPrestador = true;
        servico(ednilson, cleber, Servico.Estado.FINALIZADO, agora.minusDays(50),
                "Pintura de muro. Muro frontal com 12 metros.", "Maringá - PR", "Rua Joubert de Carvalho, 300")
                .avaliadoPeloPrestador = true;

        // ---- serviço que o Cleber contratou (ele também é contratante)
        servico(cleber, lucas, Servico.Estado.EM_ANDAMENTO, agora.minusDays(3),
                "Trocar o sifão da pia da cozinha. Está vazando na rosca.", "Maringá - PR", "Rua Pioneiro Antonio Zanetti, 10");

        // ---- avaliações com comentário
        avaliacao(pinturaParede.id, paula, cleber, true, 5, "Serviço impecável, deixou tudo limpo e no prazo combinado.", agora.minusDays(11));
        avaliacao(0, pedro, cleber, true, 4, "Bom acabamento. Só atrasou um pouco no primeiro dia.", agora.minusDays(24));
        avaliacao(0, ednilson, cleber, true, 4, "Muito educado e cuidadoso com os móveis.", agora.minusDays(36));
        avaliacao(rebocar.id, joao, mario, true, 4, "Trabalho bom, entregou no prazo.", agora.minusDays(28));
        avaliacao(0, cleber, joao, false, 5, "Cliente educado, explicou bem o serviço e foi pontual na conversa.", agora.minusDays(10));
        avaliacao(rebocar.id, mario, joao, false, 5, "Combinou tudo no chat e cumpriu o acordo.", agora.minusDays(28));
        avaliacao(0, lucas, cleber, false, 5, "Cliente atencioso, explicou bem o que precisava.", agora.minusDays(20));
        avaliacao(0, mario, cleber, false, 4, "Combinou direitinho no chat e foi pontual.", agora.minusDays(33));

        // ---- conversas e mensagens
        Conversa cMichael = conversa(joao, michael);
        aviso(cMichael, "Pedido enviado em " + dm(agora.minusDays(9)) + " · Instalar um ventilador de teto na sala", agora.minusDays(9));
        msg(cMichael, michael, "Oi, João! Vi o seu pedido do ventilador de teto. A fiação já está no ponto?", agora.minusDays(9), true);
        msg(cMichael, joao, "Oi! Já está, só falta fixar e conectar.", agora.minusDays(9).plusMinutes(8), true);
        msg(cMichael, michael, "Perfeito. Consigo ir na quinta à tarde, leva umas 2 horas. Fica R$ 150.", agora.minusDays(9).plusMinutes(13), true);
        msg(cMichael, joao, "Fechado, pode ser quinta!", agora.minusDays(9).plusMinutes(18), true);
        aviso(cMichael, "Michael Silva aceitou o pedido", agora.minusDays(9).plusMinutes(20));
        msg(cMichael, michael, "Serviço feito! Marquei como concluído por aqui, é só você confirmar também.", agora.minusDays(2), false);

        Conversa cCleberJoao = conversa(joao, cleber);
        aviso(cCleberJoao, "Pedido enviado em " + dm(agora.minusDays(12)) + " · Pintura de parede", agora.minusDays(12));
        msg(cCleberJoao, joao, "Oi Cleber, tudo bem? Preciso pintar a parede da sala.", agora.minusDays(12), true);
        msg(cCleberJoao, cleber, "Obrigado pela avaliação!", agora.minusDays(10), true);

        Conversa cLucasJoao = conversa(joao, lucas);
        aviso(cLucasJoao, "Pedido enviado em " + dm(agora.minusDays(1)) + " · Vazamento do cano da pia", agora.minusDays(1));
        msg(cLucasJoao, lucas, "Olá! Vi o pedido do vazamento.", agora.minusHours(5), false);
        msg(cLucasJoao, lucas, "Posso ir amanhã cedo.", agora.minusHours(4), false);

        Conversa cPedro = conversa(pedro, cleber);
        aviso(cPedro, "Pedido recebido em " + dm(agora.minusDays(6)) + " · Pintar portão", agora.minusDays(6));
        msg(cPedro, pedro, "Olá, Cleber! Preciso pintar o portão da garagem, ele está enferrujado.", agora.minusDays(6), true);
        msg(cPedro, cleber, "Olá, Pedro! Preciso lixar antes de pintar. Consigo na sexta, umas 3 horas. Fica R$ 200 com a tinta por sua conta.",
                agora.minusDays(6).plusMinutes(12), true);
        msg(cPedro, pedro, "Combinado, te espero às 9h.", agora.minusDays(6).plusMinutes(20), true);
        aviso(cPedro, "Cleber Santana aceitou o pedido", agora.minusDays(6).plusMinutes(21));
        msg(cPedro, pedro, "Aproveitando, queria orçar o muro também.", agora.minusHours(3), false);

        Conversa cPaula = conversa(paula, cleber);
        aviso(cPaula, "Pedido recebido em " + dm(agora.minusMinutes(15)) + " · Pintura de quarto", agora.minusMinutes(15));
        msg(cPaula, paula, "Qual o tamanho do quarto?", agora.minusMinutes(14), false);

        Conversa cEverson = conversa(everson, cleber);
        aviso(cEverson, "Pedido recebido em " + dm(agora.minusDays(1)) + " · Pintura de fachada", agora.minusDays(1));
        msg(cEverson, everson, "Pode me passar um orçamento?", agora.minusHours(20), false);

        Conversa cLucasCleber = conversa(cleber, lucas);
        aviso(cLucasCleber, "Pedido enviado em " + dm(agora.minusDays(3)) + " · Trocar o sifão da pia da cozinha", agora.minusDays(3));
        msg(cLucasCleber, lucas, "Posso ir amanhã cedo.", agora.minusDays(2), true);

        // ---- notificações iniciais
        notificar(joao, "contratar", "msg", "Michael Silva", "enviou uma mensagem em “Instalar um ventilador de teto na sala”",
                "mensagens-cliente.html?id=" + cMichael.id, agora.minusMinutes(20), false);
        notificar(joao, "contratar", "check", "Michael Silva", "marcou “Instalar um ventilador de teto na sala” como concluído. Confirme para finalizar.",
                "cliente-servico-detalhe.html?id=" + ventilador.id, agora.minusHours(2), false);
        notificar(joao, "contratar", "award", "", "Avaliação liberada: avalie Cleber Santana pelo serviço “Pintura de parede”",
                "avaliar-prestador.html?servico=" + pinturaParede.id, agora.minusDays(3), true);
        notificar(cleber, "prestacao", "briefcase", "Paula Ribeiro", "fez um novo pedido: “Pintura de quarto”",
                "prestador-pedidos.html", agora.minusMinutes(15), false);
        notificar(cleber, "prestacao", "msg", "Pedro Alberto", "enviou uma mensagem em “Pintar portão”",
                "mensagens-prestador.html?id=" + cPedro.id, agora.minusHours(1), false);
        notificar(cleber, "prestacao", "award", "", "Avaliação liberada: avalie João Dantas pelo serviço “Pintura de parede”",
                "avaliar-cliente.html?servico=" + pinturaParede.id, agora.minusDays(3), true);
        notificar(cleber, "contratar", "msg", "Lucas Machado", "enviou uma mensagem em “Trocar o sifão da pia da cozinha”",
                "mensagens-cliente.html?id=" + cLucasCleber.id, agora.minusDays(2), true);

        // ---- métricas dos últimos 30 dias (curvas de exemplo)
        for (Usuario u : usuarios) {
            if (!u.ehPrestador) continue;
            Metrica m = metrica(u.id);
            double escala = 0.6 + (u.id % 5) * 0.2;
            for (int i = 0; i < 30; i++) {
                m.acessos[i] = (int) ((46 + 22 * Math.sin(i / 3.0) + i * 1.6) * escala);
                m.aparicoes[i] = (int) ((130 + 45 * Math.sin(i / 2.5 + 1) + i * 3) * escala);
            }
        }
    }

    // ---------------------------------------------------------------- auxiliares da semeadura

    private String dm(LocalDateTime t) { return String.format("%02d/%02d", t.getDayOfMonth(), t.getMonthValue()); }

    private Usuario contratante(String nome, String email, String tel, String cor, double nota, int qtd) {
        Usuario u = new Usuario();
        u.id = proximoId();
        u.nome = nome;
        u.email = email;
        u.telefone = tel;
        u.senha = "12345678";
        u.corFoto = cor;
        u.notaBaseContratante = nota;
        u.qtdBaseContratante = qtd;
        usuarios.add(u);
        return u;
    }

    private Usuario prestador(String nome, String email, String tel, String cor, String categoria, Plano plano,
                              String cidade, double nota, int qtdNotas, int concluidos, boolean ativo) {
        Usuario u = contratante(nome, email, tel, cor, 0, 0);
        u.ehPrestador = true;
        u.cpf = String.format("%011d", 10000000000L + u.id);
        u.categorias.add(categoria);
        u.plano = plano;
        u.cidadeAtuacao = cidade;
        u.notaBasePrestador = nota;
        u.qtdBasePrestador = qtdNotas;
        u.concluidosBase = concluidos;
        u.perfilAtivo = ativo;
        u.descricao = categoria + " autônomo. Atendimento com pontualidade e acabamento caprichado.";
        return u;
    }

    private Servico servico(Usuario contratante, Usuario prestador, Servico.Estado estado, LocalDateTime criado,
                            String descricao, String cidade, String endereco) {
        Servico s = new Servico();
        s.id = proximoId();
        s.contratanteId = contratante.id;
        s.prestadorId = prestador.id;
        s.estado = estado;
        s.criadoEm = criado;
        s.descricao = descricao;
        s.cidade = cidade;
        s.endereco = endereco;
        if (estado != Servico.Estado.AGUARDANDO_ACEITE) s.aceitoEm = criado.plusMinutes(20);
        if (estado == Servico.Estado.FINALIZADO) {
            s.concluidoPeloContratante = true;
            s.concluidoPeloPrestador = true;
        }
        servicos.add(s);
        return s;
    }

    private void avaliacao(long servicoId, Usuario autor, Usuario alvo, boolean comoPrestador, int nota, String comentario,
                           LocalDateTime data) {
        Avaliacao a = new Avaliacao();
        a.id = proximoId();
        a.servicoId = servicoId;
        a.autorId = autor.id;
        a.alvoId = alvo.id;
        a.alvoComoPrestador = comoPrestador;
        a.nota = nota;
        a.comentario = comentario;
        a.data = data;
        avaliacoes.add(a);
    }

    private Conversa conversa(Usuario contratante, Usuario prestador) {
        Conversa c = new Conversa();
        c.id = proximoId();
        c.contratanteId = contratante.id;
        c.prestadorId = prestador.id;
        conversas.add(c);
        return c;
    }

    private void msg(Conversa c, Usuario autor, String texto, LocalDateTime t, boolean lida) {
        mensagem(c, autor.id, texto, t, lida);
    }

    private void aviso(Conversa c, String texto, LocalDateTime t) {
        mensagem(c, 0, texto, t, true);
    }

    private void mensagem(Conversa c, long autorId, String texto, LocalDateTime t, boolean lida) {
        Mensagem m = new Mensagem();
        m.id = proximoId();
        m.conversaId = c.id;
        m.autorId = autorId;
        m.texto = texto;
        m.instante = t;
        m.lida = lida;
        mensagens.add(m);
    }

    private void notificar(Usuario u, String area, String icone, String quem, String texto, String link,
                           LocalDateTime t, boolean lida) {
        Notificacao n = new Notificacao();
        n.id = proximoId();
        n.usuarioId = u.id;
        n.area = area;
        n.icone = icone;
        n.quem = quem;
        n.texto = texto;
        n.link = link;
        n.instante = t;
        n.lida = lida;
        notificacoes.add(n);
    }
}
