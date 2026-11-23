package br.fixforme.servico;

import br.fixforme.comum.Excecoes.RegraDeNegocioException;
import br.fixforme.comum.Formatos;
import br.fixforme.modelo.Banco;
import br.fixforme.modelo.Denuncia;
import br.fixforme.modelo.Usuario;
import br.fixforme.web.Dto.DenunciaReq;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DenunciaService {

    public static final List<String> MOTIVOS =
            List.of("Fraude ou golpe", "Abuso ou assédio", "Conduta inadequada", "Perfil falso", "Outro");

    private final Banco banco;

    public DenunciaService(Banco banco) {
        this.banco = banco;
    }

    public void denunciar(Usuario eu, DenunciaReq r) {
        Usuario alvo = banco.usuario(r.alvoId());
        if (alvo == null) throw new RegraDeNegocioException("Perfil não encontrado.");
        if (alvo.id == eu.id) throw new RegraDeNegocioException("Você não pode denunciar o seu próprio perfil.");
        if (r.motivo() == null || !MOTIVOS.contains(r.motivo())) throw new RegraDeNegocioException("Escolha o motivo da denúncia.");
        if (Formatos.vazio(r.detalhes()) || r.detalhes().strip().length() < 10) {
            throw new RegraDeNegocioException("Descreva o que aconteceu (mínimo de 10 letras).");
        }
        Denuncia d = new Denuncia();
        d.id = banco.proximoId();
        d.autorId = eu.id;
        d.alvoId = alvo.id;
        d.motivo = r.motivo();
        d.detalhes = r.detalhes().strip();
        d.criadaEm = LocalDateTime.now();
        banco.denuncias.add(d);          // a moderação analisaria esta lista
    }
}
