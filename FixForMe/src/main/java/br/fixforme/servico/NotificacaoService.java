package br.fixforme.servico;

import br.fixforme.comum.Excecoes.NaoEncontradoException;
import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Notificacao;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.NotificacaoDTO;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/** Avisos para o usuário. Cada aviso pertence a uma área: "contratar" ou "prestacao". */
@Service
public class NotificacaoService {

    private final Banco banco;

    public NotificacaoService(Banco banco) {
        this.banco = banco;
    }

    public void criar(long usuarioId, String area, String icone, String quem, String texto, String link) {
        Notificacao n = new Notificacao();
        n.id = banco.proximoId();
        n.usuarioId = usuarioId;
        n.area = area;
        n.icone = icone;
        n.quem = quem;
        n.texto = texto;
        n.link = link;
        n.instante = LocalDateTime.now();
        banco.inserir(n);
    }

    public List<NotificacaoDTO> listar(Usuario eu, String area) {
        validarArea(area);
        return banco.notificacoes.stream()
                .filter(n -> n.usuarioId == eu.id && n.area.equals(area))
                .sorted(Comparator.comparing((Notificacao n) -> n.instante).reversed())
                .map(n -> new NotificacaoDTO(n.id, n.icone, n.quem, n.texto, Formatos.relativo(n.instante), n.link, !n.lida))
                .toList();
    }

    public int naoLidas(Usuario eu, String area) {
        return (int) banco.notificacoes.stream()
                .filter(n -> n.usuarioId == eu.id && n.area.equals(area) && !n.lida).count();
    }

    public void marcarLida(Usuario eu, long id) {
        Notificacao n = banco.notificacoes.stream().filter(x -> x.id == id && x.usuarioId == eu.id).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Notificação não encontrada."));
        n.lida = true;
        banco.atualizar(n);
    }

    private void validarArea(String area) {
        if (!"contratar".equals(area) && !"prestacao".equals(area)) {
            throw new RegraDeNegocioException("Área inválida: " + area);
        }
    }
}
