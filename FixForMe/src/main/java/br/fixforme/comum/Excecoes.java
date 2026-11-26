package br.fixforme.comum;

/**
 * Erros que as regras de negócio lançam. O TratadorDeErros (pacote web) transforma cada um
 * em uma resposta HTTP com {"mensagem": "..."}, e o JavaScript mostra essa mensagem na tela.
 */
public final class Excecoes {

    private Excecoes() {}

    /** Dado inválido ou ação não permitida agora (HTTP 400). Ex.: "E-mail já cadastrado." */
    public static class RegraDeNegocioException extends RuntimeException {
        public RegraDeNegocioException(String mensagem) { super(mensagem); }
    }

    /** Usuário não está logado (HTTP 401). O JavaScript leva para o login. */
    public static class NaoAutenticadoException extends RuntimeException {
        public NaoAutenticadoException() { super("Faça login para continuar."); }
    }

    /** Logado, mas sem permissão para isso (HTTP 403). Ex.: contratante tentando abrir a área do prestador. */
    public static class ProibidoException extends RuntimeException {
        public ProibidoException(String mensagem) { super(mensagem); }
    }

    /** Item que não existe (HTTP 404). */
    public static class NaoEncontradoException extends RuntimeException {
        public NaoEncontradoException(String mensagem) { super(mensagem); }
    }

    /** Falha ao ler ou gravar no MySQL (HTTP 500). */
    public static class ErroDeBancoException extends RuntimeException {
        public ErroDeBancoException(Throwable causa) {
            super("Erro ao acessar o banco de dados: " + causa.getMessage(), causa);
        }
    }
}
