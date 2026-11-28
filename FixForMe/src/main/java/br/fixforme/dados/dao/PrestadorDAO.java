package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Plano;
import br.fixforme.modelo.Usuario;
import java.sql.*;
import java.util.List;

/** Tabela Prestador: só a parte "prestador" da conta; nome, e-mail etc. ficam no ContratanteDAO. */
public class PrestadorDAO {

    public void inserir(Usuario u) throws SQLException {
        String sql = "INSERT INTO Prestador (cpf, cidade, endereco, genero, ativo, notaPrestador, qtdAvaliacoesPrestador, servicosPrestados, idPlano, idContratante) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        executar(sql, u);
    }

    /** Devolve quantas linhas mudou (0 = este contratante ainda não é prestador). */
    public int alterar(Usuario u) throws SQLException {
        String sql = "UPDATE Prestador SET cpf=?, cidade=?, endereco=?, genero=?, ativo=?, notaPrestador=?, qtdAvaliacoesPrestador=?, servicosPrestados=?, idPlano=? WHERE idContratante=?";
        return executar(sql, u);
    }

    private int executar(String sql, Usuario u) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.cpf);
            ps.setString(2, u.cidadeAtuacao);
            ps.setString(3, u.endereco);
            ps.setString(4, u.genero);
            ps.setBoolean(5, u.perfilAtivo);
            ps.setDouble(6, u.notaBasePrestador);
            ps.setInt(7, u.qtdBasePrestador);
            ps.setInt(8, u.concluidosBase);
            ps.setInt(9, u.plano.ordinal());   // id do Plano = posição no enum (0 Gratuito ... 3 Ouro)
            ps.setLong(10, u.id);
            return ps.executeUpdate();
        }
    }

    public void remover(long idContratante) throws SQLException {
        String sql = "DELETE FROM Prestador WHERE idContratante=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idContratante);
            ps.executeUpdate();
        }
    }

    /** Lê a tabela e completa, na lista já carregada pelo ContratanteDAO, quem é prestador. */
    public void carregarEm(List<Usuario> usuarios) throws SQLException {
        String sql = "SELECT * FROM Prestador";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long id = rs.getLong("idContratante");
                Usuario u = usuarios.stream().filter(x -> x.id == id).findFirst().orElseThrow();
                u.ehPrestador = true;
                u.cpf = rs.getString("cpf");
                u.cidadeAtuacao = rs.getString("cidade");
                u.endereco = rs.getString("endereco");
                u.genero = rs.getString("genero");
                u.perfilAtivo = rs.getBoolean("ativo");
                u.notaBasePrestador = rs.getDouble("notaPrestador");
                u.qtdBasePrestador = rs.getInt("qtdAvaliacoesPrestador");
                u.concluidosBase = rs.getInt("servicosPrestados");
                u.plano = Plano.values()[rs.getInt("idPlano")];
            }
        }
    }
}
