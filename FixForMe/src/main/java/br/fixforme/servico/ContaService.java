package br.fixforme.servico;

import br.fixforme.comum.Catalogo;
import br.fixforme.comum.Excecoes.NaoEncontradoException;
import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.AtualizarContaReq;
import br.fixforme.web.Dto.CadastroContratanteReq;
import br.fixforme.web.Dto.CadastroPrestadorReq;
import br.fixforme.web.Dto.MinhaContaDTO;
import br.fixforme.web.Dto.SessaoDTO;
import br.fixforme.web.Dto.TornarSePrestadorReq;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/** Login, cadastros e dados da conta. */
@Service
public class ContaService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final Banco banco;
    private final NotificacaoService notificacoes;
    private final ReputacaoService reputacao;

    public ContaService(Banco banco, NotificacaoService notificacoes, ReputacaoService reputacao) {
        this.banco = banco;
        this.notificacoes = notificacoes;
        this.reputacao = reputacao;
    }

    // ------------------------------------------------------------------ login e sessão

    public Usuario entrar(String email, String senha) {
        Usuario u = banco.usuarioPorEmail(email);
        if (u == null || senha == null || !u.senha.equals(senha)) {
            // a mesma mensagem nos dois casos, para não revelar quais e-mails existem
            throw new RegraDeNegocioException("E-mail ou senha incorretos.");
        }
        return u;
    }

    /** Resumo usado pelo cabeçalho de todas as telas. */
    public SessaoDTO sessao(Usuario u) {
        if (u == null) return new SessaoDTO(false, 0, "", "", "", false, 0, 0);
        return new SessaoDTO(true, u.id, u.nome, Formatos.iniciais(u.nome), u.corFoto, u.ehPrestador,
                notificacoes.naoLidas(u, "contratar"), u.ehPrestador ? notificacoes.naoLidas(u, "prestacao") : 0);
    }

    // ------------------------------------------------------------------ cadastros

    public Usuario cadastrarContratante(CadastroContratanteReq r) {
        validarDadosBasicos(r.nome(), r.email(), r.telefone(), null);
        validarSenha(r.senha(), r.confirmaSenha());
        Usuario u = novoUsuario(r.nome(), r.email(), r.telefone(), r.senha());
        banco.inserir(u);
        return u;
    }

    public Usuario cadastrarPrestador(CadastroPrestadorReq r) {
        validarDadosBasicos(r.nome(), r.email(), r.telefone(), null);
        validarSenha(r.senha(), r.confirmaSenha());
        validarDadosDePrestador(r.cpf(), r.nascimento(), r.endereco(), r.genero(), r.categoria(), r.cidade());
        Usuario u = novoUsuario(r.nome(), r.email(), r.telefone(), r.senha());
        virarPrestador(u, r.cpf(), r.endereco(), r.genero(), r.categoria(), r.cidade());
        banco.inserir(u);
        return u;
    }

    /** O contratante vira prestador: mantém a conta e tudo o que já tinha. */
    public void tornarSePrestador(Usuario u, TornarSePrestadorReq r) {
        if (u.ehPrestador) throw new RegraDeNegocioException("Você já é prestador.");
        validarDadosDePrestador(r.cpf(), r.nascimento(), r.endereco(), r.genero(), r.categoria(), r.cidade());
        virarPrestador(u, r.cpf(), r.endereco(), r.genero(), r.categoria(), r.cidade());
        banco.atualizar(u);
    }

    // ------------------------------------------------------------------ minha conta (contratante)

    public MinhaContaDTO minhaConta(Usuario u) {
        return new MinhaContaDTO(u.nome, u.email, u.telefone, Formatos.iniciais(u.nome), u.corFoto,
                reputacao.notaComoContratante(u), reputacao.qtdComoContratante(u),
                reputacao.servicosContratados(u), reputacao.servicosContratadosFinalizados(u),
                reputacao.comentarios(u.id, false));
    }

    public void atualizarConta(Usuario u, AtualizarContaReq r) {
        validarDadosBasicos(r.nome(), r.email(), r.telefone(), u);
        if (!Formatos.vazio(r.novaSenha())) {
            if (r.novaSenha().length() < 8) throw new RegraDeNegocioException("A nova senha precisa ter pelo menos 8 caracteres.");
            u.senha = r.novaSenha();
        }
        u.nome = r.nome().strip();
        u.email = r.email().strip();
        u.telefone = r.telefone().strip();
        banco.atualizar(u);
    }

    // ------------------------------------------------------------------ validações (também usadas pelo PrestadorService)

    /** "atual" é a própria pessoa (ao editar), para o e-mail dela não contar como repetido. */
    public void validarDadosBasicos(String nome, String email, String telefone, Usuario atual) {
        if (Formatos.vazio(nome) || nome.strip().length() < 3) throw new RegraDeNegocioException("Informe o nome completo.");
        if (Formatos.vazio(email) || !EMAIL.matcher(email.strip()).matches()) throw new RegraDeNegocioException("Informe um e-mail válido.");
        Usuario outro = banco.usuarioPorEmail(email);
        if (outro != null && (atual == null || outro.id != atual.id)) throw new RegraDeNegocioException("Este e-mail já está cadastrado.");
        String digitos = telefone == null ? "" : telefone.replaceAll("\\D", "");
        if (digitos.length() < 10 || digitos.length() > 11) throw new RegraDeNegocioException("Informe um telefone válido, com DDD.");
    }

    private void validarSenha(String senha, String confirma) {
        if (senha == null || senha.length() < 8) throw new RegraDeNegocioException("A senha precisa ter pelo menos 8 caracteres.");
        if (!senha.equals(confirma)) throw new RegraDeNegocioException("As senhas não são iguais.");
    }

    private void validarDadosDePrestador(String cpf, String nascimento, String endereco, String genero,
                                         List<String> categorias, String cidade) {
        String digitos = cpf == null ? "" : cpf.replaceAll("\\D", "");
        // (só confere o tamanho; a conferência dos dígitos verificadores do CPF fica como melhoria)
        if (digitos.length() != 11) throw new RegraDeNegocioException("Informe um CPF com 11 números.");
        if (banco.usuarios.stream().anyMatch(u -> digitos.equals(u.cpf))) throw new RegraDeNegocioException("Este CPF já está cadastrado.");
        try {
            LocalDate nasc = LocalDate.parse(nascimento);
            if (nasc.isAfter(LocalDate.now())) throw new RegraDeNegocioException("A data de nascimento não pode ser no futuro.");
        } catch (DateTimeParseException | NullPointerException e) {
            throw new RegraDeNegocioException("Informe a data de nascimento.");
        }
        if (Formatos.vazio(endereco)) throw new RegraDeNegocioException("Informe o endereço.");
        if (genero == null || !Catalogo.GENEROS.contains(genero)) throw new RegraDeNegocioException("Escolha o gênero.");
        if (categorias == null || categorias.isEmpty()) throw new RegraDeNegocioException("Escolha pelo menos uma categoria de serviço.");
        if (!Catalogo.CATEGORIAS.containsAll(categorias)) throw new RegraDeNegocioException("Categoria inválida.");
        if (Formatos.vazio(cidade)) throw new RegraDeNegocioException("Informe a cidade onde você trabalha.");
    }

    private Usuario novoUsuario(String nome, String email, String telefone, String senha) {
        Usuario u = new Usuario();
        u.id = banco.proximoId();
        u.nome = nome.strip();
        u.email = email.strip();
        u.telefone = telefone.strip();
        u.senha = senha;
        u.corFoto = "ph" + (u.id % 6 + 1);
        return u;
    }

    private void virarPrestador(Usuario u, String cpf, String endereco, String genero, List<String> categorias, String cidade) {
        u.ehPrestador = true;
        u.cpf = cpf.replaceAll("\\D", "");
        u.endereco = endereco.strip();
        u.genero = genero;
        u.categorias = new ArrayList<>(categorias);
        u.cidadeAtuacao = cidade.strip();
        u.perfilAtivo = true;
        u.descricao = "";
    }

    public Usuario exigir(long id) {
        Usuario u = banco.usuario(id);
        if (u == null) throw new NaoEncontradoException("Usuário não encontrado.");
        return u;
    }
}
