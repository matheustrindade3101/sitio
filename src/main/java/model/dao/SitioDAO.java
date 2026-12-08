package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Proprietario;
import model.bean.Sitio;

public class SitioDAO {
    public List<Sitio> read() throws SQLException {
        String sql = """
                SELECT s.*, p.nome_proprietario, p.email_proprietario
                FROM sitio s JOIN proprietario p ON p.id_proprietario = s.id_proprietario
                ORDER BY s.nome_sitio, s.id_sitio
                """;
        List<Sitio> registros = new ArrayList<>();
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Proprietario proprietario = new Proprietario();
                proprietario.setIdProprietario(rs.getInt("id_proprietario"));
                proprietario.setNomeProprietario(rs.getString("nome_proprietario"));
                proprietario.setEmailProprietario(rs.getString("email_proprietario"));
                registros.add(new Sitio(rs.getInt("id_sitio"), rs.getString("nome_sitio"),
                        rs.getString("localizacao_sitio"), proprietario));
            }
        }
        return registros;
    }

    public void create(Sitio sitio) throws SQLException {
        String sql = """
                INSERT INTO sitio (nome_sitio, localizacao_sitio, id_proprietario)
                VALUES (?, ?, ?)
                """;
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherParametros(stmt, sitio);
            stmt.executeUpdate();
        }
    }

    public void update(Sitio sitio) throws SQLException {
        String sql = """
                UPDATE sitio SET nome_sitio = ?, localizacao_sitio = ?, id_proprietario = ?
                WHERE id_sitio = ?
                """;
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherParametros(stmt, sitio);
            stmt.setInt(4, sitio.id());
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("O registro não está mais disponível.");
            }
        }
    }

    public void destroy(Sitio sitio) throws SQLException {
        String sql = "DELETE FROM sitio WHERE id_sitio = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, sitio.id());
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("O registro não está mais disponível.");
            }
        }
    }

    private void preencherParametros(PreparedStatement stmt, Sitio sitio) throws SQLException {
        stmt.setString(1, sitio.nome());
        stmt.setString(2, sitio.localizacao());
        stmt.setInt(3, sitio.proprietario().getIdProprietario());
    }
}
