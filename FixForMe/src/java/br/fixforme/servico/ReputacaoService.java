package br.fixforme.servico;

import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Avaliacao;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Servico;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.AvaliacaoDTO;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Notas e contadores. Cada pessoa tem DUAS reputações:
 *  - como prestador (avaliações feitas por clientes);
 *  - como contratante (avaliações feitas por prestadores).
 * A nota é a média entre o histórico "importado" (campos *Base do Usuario) e as avaliações reais.
 */
@Service
public class ReputacaoService {

    private final Banco banco;

    public ReputacaoService(Banco banco) {
        this.banco = banco;
    }

    public List<Avaliacao> recebidas(long alvoId, boolean comoPrestador) {
        return banco.avaliacoes.stream()
                .filter(a -> a.alvoId == alvoId && a.alvoComoPrestador == comoPrestador)
                .sorted(Comparator.comparing((Avaliacao a) -> a.data).reversed())
                .toList();
    }

    public double notaComoPrestador(Usuario u) {
        return media(u.notaBasePrestador, u.qtdBasePrestador, recebidas(u.id, true));
    }

    public int qtdComoPrestador(Usuario u) {
        return u.qtdBasePrestador + recebidas(u.id, true).size();
    }

    public double notaComoContratante(Usuario u) {
        return media(u.notaBaseContratante, u.qtdBaseContratante, recebidas(u.id, false));
    }

    public int qtdComoContratante(Usuario u) {
        return u.qtdBaseContratante + recebidas(u.id, false).size();
    }

    /** Comentários (só as avaliações reais, que têm texto), do mais novo para o mais antigo. */
    public List<AvaliacaoDTO> comentarios(long alvoId, boolean comoPrestador) {
        return recebidas(alvoId, comoPrestador).stream().map(a -> {
            Usuario autor = banco.usuario(a.autorId);
            return new AvaliacaoDTO(autor.nome, Formatos.iniciais(autor.nome), autor.corFoto,
                    a.nota, a.comentario, Formatos.data(a.data));
        }).toList();
    }

    public int servicosConcluidos(Usuario prestador) {
        long reais = banco.servicos.stream()
                .filter(s -> s.prestadorId == prestador.id && s.estado == Servico.Estado.FINALIZADO).count();
        return prestador.concluidosBase + (int) reais;
    }

    /** Serviços que a pessoa contratou e ainda valem (cancelados e recusados saem do histórico). */
    public int servicosContratados(Usuario u) {
        return (int) banco.servicos.stream()
                .filter(s -> s.contratanteId == u.id
                        && s.estado != Servico.Estado.CANCELADO && s.estado != Servico.Estado.RECUSADO)
                .count();
    }

    public int servicosContratadosFinalizados(Usuario u) {
        return (int) banco.servicos.stream()
                .filter(s -> s.contratanteId == u.id && s.estado == Servico.Estado.FINALIZADO).count();
    }

    private double media(double base, int qtdBase, List<Avaliacao> reais) {
        double soma = base * qtdBase + reais.stream().mapToInt(a -> a.nota).sum();
        int n = qtdBase + reais.size();
        return n == 0 ? 0 : Formatos.umaCasa(soma / n);
    }
}
