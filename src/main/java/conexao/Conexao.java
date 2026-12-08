/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuário
 */
public class Conexao {
    private static final Path ARQUIVO_LOCAL = Path.of("mysql.local.properties");

    public static Connection getConexao() throws SQLException {
        Properties config = new Properties();
        if (Files.exists(ARQUIVO_LOCAL)) {
            try (var entrada = Files.newInputStream(ARQUIVO_LOCAL)) {
                config.load(entrada);
            } catch (IOException ex) {
                throw new SQLException("Falha ao ler " + ARQUIVO_LOCAL, ex);
            }
        }
        return DriverManager.getConnection(
                config.getProperty("url", "jdbc:mysql://localhost:3306/db_sitio"),
                config.getProperty("usuario", "root"),
                config.getProperty("senha", ""));
    }

    public static void fecharConexao(Connection con) {
        try {
            if (con != null) {
                con.close();
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public static void fecharConexao(Connection con, PreparedStatement stmt) {
        try {
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexao.class.getName()).log(Level.SEVERE, null, ex);
        }
        fecharConexao(con);
    }
    
    public static void fecharConexao(Connection con, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexao.class.getName()).log(Level.SEVERE, null, ex);
        }
        fecharConexao(con, stmt);
    }
}
