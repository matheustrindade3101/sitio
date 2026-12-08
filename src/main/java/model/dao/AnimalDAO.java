package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Proprietario;
import model.bean.Especie;
import model.bean.Sitio;
import model.bean.Animal;

public class AnimalDAO {
    public List<Animal> read() throws SQLException {
        String sql = """
                SELECT a.*, s.nome_sitio, s.localizacao_sitio, s.id_proprietario,
                       p.nome_proprietario, p.email_proprietario, e.nome_especie
                FROM animal a JOIN sitio s ON s.id_sitio = a.id_sitio
                JOIN proprietario p ON p.id_proprietario = s.id_proprietario
                JOIN especie e ON e.id_especie = a.id_especie
                ORDER BY a.nome_animal, a.id_animal
                """;
        List<Animal> registros = new ArrayList<>();
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                registros.add(lerAnimal(rs));
            }
        }
        return registros;
    }

    static Animal lerAnimal(ResultSet rs) throws SQLException {
        Proprietario proprietario = new Proprietario();
        proprietario.setIdProprietario(rs.getInt("id_proprietario"));
        proprietario.setNomeProprietario(rs.getString("nome_proprietario"));
        proprietario.setEmailProprietario(rs.getString("email_proprietario"));
        Sitio sitio = new Sitio(rs.getInt("id_sitio"), rs.getString("nome_sitio"),
                rs.getString("localizacao_sitio"), proprietario);
        Especie especie = new Especie();
        especie.setIdEspecie(rs.getInt("id_especie"));
        especie.setNomeEspecie(rs.getString("nome_especie"));
        return new Animal(rs.getInt("id_animal"), rs.getString("nome_animal"),
                rs.getDate("data_nascimento_animal").toLocalDate(), rs.getString("sexo_animal"),
                sitio, especie);
    }

    public void create(Animal animal) throws SQLException {
        String sql = """
                INSERT INTO animal (nome_animal, data_nascimento_animal, sexo_animal, id_sitio, id_especie)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherParametros(stmt, animal);
            stmt.executeUpdate();
        }
    }

    public void update(Animal animal) throws SQLException {
        String sql = """
                UPDATE animal SET nome_animal = ?, data_nascimento_animal = ?, sexo_animal = ?, id_sitio = ?, id_especie = ?
                WHERE id_animal = ?
                """;
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherParametros(stmt, animal);
            stmt.setInt(6, animal.id());
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("O registro não está mais disponível.");
            }
        }
    }

    public void destroy(Animal animal) throws SQLException {
        String sql = "DELETE FROM animal WHERE id_animal = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, animal.id());
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("O registro não está mais disponível.");
            }
        }
    }

    private void preencherParametros(PreparedStatement stmt, Animal animal) throws SQLException {
        stmt.setString(1, animal.nome());
        stmt.setDate(2, Date.valueOf(animal.nascimento()));
        stmt.setString(3, animal.sexo());
        stmt.setInt(4, animal.sitio().id());
        stmt.setInt(5, animal.especie().getIdEspecie());
    }
}
