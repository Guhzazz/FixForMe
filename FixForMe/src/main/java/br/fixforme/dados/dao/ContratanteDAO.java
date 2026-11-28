package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tabela Contratante: os dados de toda conta (o prestador também é contratante). */
public class ContratanteDAO {

    public void inserir(Usuario u) throws SQLException {
        String sql = "INSERT INTO Contratante (Nome, Senha, Email, Telefone, NotaContratante, QtdAvaliacoesContratante, DataCriacao, Descricao, ServicosContratados, CorFoto, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        executar(sql, u);
    }

    public void alterar(Usuario u) throws SQLException {
        String sql = "UPDATE Contratante SET Nome=?, Senha=?, Email=?, Telefone=?, NotaContratante=?, QtdAvaliacoesContratante=?, DataCriacao=?, Descricao=?, ServicosContratados=?, CorFoto=? WHERE id=?";
        executar(sql, u);
    }

    /** inserir e alterar usam os mesmos campos, na mesma ordem (o id por último). */
    private void executar(String sql, Usuario u) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.nome);
            ps.setString(2, u.senha);
            ps.setString(3, u.email);
            ps.setString(4, u.telefone);
            ps.setDouble(5, u.notaBaseContratante);
            ps.setInt(6, u.qtdBaseContratante);
            ps.setDate(7, Date.valueOf(u.criadoEm));
            ps.setString(8, u.descricao);
            ps.setInt(9, 0);   // não usado: o sistema conta pelos serviços (ReputacaoService)
            ps.setString(10, u.corFoto);
            ps.setLong(11, u.id);
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Contratante WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Contratante";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.id = rs.getLong("id");
                u.nome = rs.getString("Nome");
                u.senha = rs.getString("Senha");
                u.email = rs.getString("Email");
                u.telefone = rs.getString("Telefone");
                u.notaBaseContratante = rs.getDouble("NotaContratante");
                u.qtdBaseContratante = rs.getInt("QtdAvaliacoesContratante");
                u.criadoEm = rs.getDate("DataCriacao").toLocalDate();
                u.descricao = rs.getString("Descricao") == null ? "" : rs.getString("Descricao");
                u.corFoto = rs.getString("CorFoto");
                lista.add(u);
            }
        }
        return lista;
    }
}
