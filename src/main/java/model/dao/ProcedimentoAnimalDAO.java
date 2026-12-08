package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.bean.Animal;
import model.bean.ProcedimentoAnimal;
import model.bean.TipoProcedimento;

public class ProcedimentoAnimalDAO {
    public List<ProcedimentoAnimal> read() throws SQLException {
        List<ProcedimentoAnimal> procedimentos = new ArrayList<>();
        String sql = """
                SELECT p.*, t.nome_procedimento, t.descricao_procedimento
                FROM procedimento_animal p JOIN tipo_procedimento t
                ON t.id_tipo_procedimento = p.id_tipo_procedimento
                ORDER BY p.data_realizacao DESC, p.id_procedimento_animal DESC
                """;
        try (Connection con = Conexao.getConexao()) {
            Map<Integer, List<Animal>> animais = consultarVinculos(con);
            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_procedimento_animal");
                    TipoProcedimento tipo = new TipoProcedimento();
                    tipo.setIdTipoProcedimento(rs.getInt("id_tipo_procedimento"));
                    tipo.setNomeProcedimento(rs.getString("nome_procedimento"));
                    tipo.setDescricaoProcedimento(rs.getString("descricao_procedimento"));
                    procedimentos.add(new ProcedimentoAnimal(id, tipo,
                            rs.getDate("data_realizacao").toLocalDate(),
                            rs.getDate("proxima_data").toLocalDate(),
                            rs.getString("obsevacao"), rs.getString("status"),
                            animais.getOrDefault(id, List.of())));
                }
            }
        }
        return procedimentos;
    }

    private Map<Integer, List<Animal>> consultarVinculos(Connection con) throws SQLException {
        String sql = """
                SELECT v.id_procedimento_animal, a.id_animal, a.nome_animal,
                       a.data_nascimento_animal, a.sexo_animal, s.id_sitio, s.nome_sitio,
                       s.localizacao_sitio, e.id_especie, e.nome_especie,
                       pr.id_proprietario, pr.nome_proprietario, pr.email_proprietario
                FROM animal_procedimento_animal v
                JOIN animal a ON a.id_animal = v.id_animal
                JOIN sitio s ON s.id_sitio = a.id_sitio
                JOIN especie e ON e.id_especie = a.id_especie
                JOIN proprietario pr ON pr.id_proprietario = s.id_proprietario
                ORDER BY a.nome_animal, a.id_animal
                """;
        Map<Integer, List<Animal>> animais = new HashMap<>();
        try (PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_procedimento_animal");
                animais.computeIfAbsent(id, chave -> new ArrayList<>())
                        .add(AnimalDAO.lerAnimal(rs));
            }
        }
        return animais;
    }

    public void create(ProcedimentoAnimal procedimento) throws SQLException {
        try (Connection con = Conexao.getConexao()) {
            con.setAutoCommit(false);
            try {
                String sql = """
                        INSERT INTO procedimento_animal
                            (id_tipo_procedimento, data_realizacao, proxima_data, obsevacao, status)
                        VALUES (?, ?, ?, ?, ?)
                        """;
                int id;
                try (PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    preencherParametros(stmt, procedimento);
                    stmt.executeUpdate();
                    try (ResultSet chaves = stmt.getGeneratedKeys()) {
                        if (!chaves.next()) {
                            throw new SQLException("O MySQL não retornou o ID do procedimento.");
                        }
                        id = chaves.getInt(1);
                    }
                }
                inserirVinculos(con, id, procedimento.animais());
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public void update(ProcedimentoAnimal procedimento) throws SQLException {
        try (Connection con = Conexao.getConexao()) {
            con.setAutoCommit(false);
            try {
                String sql = """
                        UPDATE procedimento_animal
                        SET id_tipo_procedimento = ?, data_realizacao = ?, proxima_data = ?,
                            obsevacao = ?, status = ?
                        WHERE id_procedimento_animal = ?
                        """;
                try (PreparedStatement stmt = con.prepareStatement(sql)) {
                    preencherParametros(stmt, procedimento);
                    stmt.setInt(6, procedimento.id());
                    verificarRegistro(stmt.executeUpdate());
                }
                excluirVinculos(con, procedimento.id());
                inserirVinculos(con, procedimento.id(), procedimento.animais());
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public void destroy(ProcedimentoAnimal procedimento) throws SQLException {
        try (Connection con = Conexao.getConexao()) {
            con.setAutoCommit(false);
            try {
                String sql = "DELETE FROM procedimento_animal WHERE id_procedimento_animal = ?";
                try (PreparedStatement stmt = con.prepareStatement(
                        "SELECT id_procedimento_animal FROM procedimento_animal "
                        + "WHERE id_procedimento_animal = ? FOR UPDATE")) {
                    stmt.setInt(1, procedimento.id());
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("O procedimento não está mais disponível.");
                        }
                    }
                }
                excluirVinculos(con, procedimento.id());
                try (PreparedStatement stmt = con.prepareStatement(sql)) {
                    stmt.setInt(1, procedimento.id());
                    verificarRegistro(stmt.executeUpdate());
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private void preencherParametros(PreparedStatement stmt, ProcedimentoAnimal procedimento)
            throws SQLException {
        stmt.setInt(1, procedimento.tipo().getIdTipoProcedimento());
        stmt.setDate(2, Date.valueOf(procedimento.realizacao()));
        stmt.setDate(3, Date.valueOf(procedimento.proximaData()));
        stmt.setString(4, procedimento.observacao());
        stmt.setString(5, procedimento.status());
    }

    private void inserirVinculos(Connection con, int id, List<Animal> animais) throws SQLException {
        if (animais.isEmpty()) {
            throw new SQLException("Selecione pelo menos um animal.");
        }
        String sql = """
                INSERT INTO animal_procedimento_animal (id_animal, id_procedimento_animal)
                VALUES (?, ?)
                """;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            for (Animal animal : animais) {
                stmt.setInt(1, animal.id());
                stmt.setInt(2, id);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void excluirVinculos(Connection con, int id) throws SQLException {
        String sql = "DELETE FROM animal_procedimento_animal WHERE id_procedimento_animal = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private void verificarRegistro(int linhas) throws SQLException {
        if (linhas == 0) {
            throw new SQLException("O procedimento não está mais disponível.");
        }
    }
}
