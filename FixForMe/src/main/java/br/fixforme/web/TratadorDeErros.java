package br.fixforme.web;

import br.fixforme.comum.Excecoes.ErroDeBancoException;
import br.fixforme.comum.Excecoes.NaoAutenticadoException;
import br.fixforme.comum.Excecoes.NaoEncontradoException;
import br.fixforme.comum.Excecoes.ProibidoException;
import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Um lugar só que transforma erros das regras em respostas HTTP.
 * O JavaScript (api.js) lê o campo "mensagem" e mostra para o usuário.
 */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<Map<String, String>> regra(RegraDeNegocioException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(NaoAutenticadoException.class)
    public ResponseEntity<Map<String, String>> semLogin(NaoAutenticadoException e) {
        return resposta(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(ProibidoException.class)
    public ResponseEntity<Map<String, String>> proibido(ProibidoException e) {
        return resposta(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(NaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ErroDeBancoException.class)
    public ResponseEntity<Map<String, String>> banco(ErroDeBancoException e) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    private ResponseEntity<Map<String, String>> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("mensagem", mensagem));
    }
}
