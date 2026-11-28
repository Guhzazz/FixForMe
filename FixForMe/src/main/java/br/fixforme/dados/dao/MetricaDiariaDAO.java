package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.dados.Banco;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.function.LongFunction;

/** Tabela MetricaDiaria: acessos ao perfil e aparições na busca, uma linha por prestador por dia. */
public class MetricaDiariaDAO {

    /** Grava os números do dia: cria a linha (prestador, dia) ou atualiza a que já existe. */
    public void salvar(long idPrestador, int acessos, int aparicoes, LocalDate dia) throws SQLException {
        String sql = "INSERT INTO MetricaDiaria (idPrestador, visualizacoes, acessos, dia) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE visualizacoes=VALUES(visualizacoes), acessos=VALUES(acessos)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPrestador);
            ps.setInt(2, aparicoes);
            ps.setInt(3, acessos);
            ps.setDate(4, Date.valueOf(dia));
            ps.executeUpdate();
        }
    }

    /** Coloca os últimos 30 dias nos vetores do Banco (a posição 29 é hoje). */
    public void carregarEm(LongFunction<Banco.Metrica> metricaDo) throws SQLException {
        String sql = "SELECT * FROM MetricaDiaria WHERE dia > ?";
        LocalDate hoje = LocalDate.now();
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(hoje.minusDays(30)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int i = 29 - (int) ChronoUnit.DAYS.between(rs.getDate("dia").toLocalDate(), hoje);
                    if (i < 0 || i > 29) continue;
                    Banco.Metrica m = metricaDo.apply(rs.getLong("idPrestador"));
                    m.acessos[i] = rs.getInt("acessos");
                    m.aparicoes[i] = rs.getInt("visualizacoes");
                }
            }
        }
    }
}
