package br.fixforme.web;

import br.fixforme.comum.Excecoes.NaoAutenticadoException;
import br.fixforme.comum.Excecoes.ProibidoException;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/**
 * Descobre quem está logado. O login grava o id do usuário na sessão (um cookie que o navegador
 * manda a cada requisição); aqui lemos esse id de volta. Os controllers chamam isto no começo
 * de cada método que exige login.
 */
@Component
public class Autenticacao {

    private static final String CHAVE = "usuarioId";

    private final Banco banco;

    public Autenticacao(Banco banco) {
        this.banco = banco;
    }

    /** Quem está logado, ou null (usado pelo cabeçalho, que também funciona sem login). */
    public Usuario talvez(HttpSession sessao) {
        Object id = sessao.getAttribute(CHAVE);
        return id == null ? null : banco.usuario((Long) id);
    }

    /** Exige login; se não houver, o erro 401 leva a tela ao login. */
    public Usuario exigir(HttpSession sessao) {
        Usuario u = talvez(sessao);
        if (u == null) throw new NaoAutenticadoException();
        return u;
    }

    /** Exige login e que a pessoa seja prestador. */
    public Usuario exigirPrestador(HttpSession sessao) {
        Usuario u = exigir(sessao);
        if (!u.ehPrestador) throw new ProibidoException("Esta área é exclusiva de prestadores.");
        return u;
    }

    public void entrar(HttpSession sessao, Usuario u) {
        sessao.setAttribute(CHAVE, u.id);
    }

    public void sair(HttpSession sessao) {
        sessao.invalidate();
    }
}
