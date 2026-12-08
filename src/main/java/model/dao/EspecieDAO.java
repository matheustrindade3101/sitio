/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.Especie;

/**
 *
 * @author Aluno
 */
public class EspecieDAO {
    public boolean create(Especie p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "INSERT INTO especie(nome_especie) VALUES (?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getNomeEspecie());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Espécie cadastrada com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar a espécie. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public ArrayList<Especie> read() {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Especie> listaEspecie = new ArrayList<>();

        try {
            con = Conexao.getConexao();
            String query = "SELECT * FROM especie";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Especie p = new Especie();
                p.setIdEspecie(rs.getInt("id_especie"));
                p.setNomeEspecie(rs.getString("nome_especie"));

                listaEspecie.add(p);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar espécies. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return listaEspecie;
    }
    public Especie read(int id) {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            con = Conexao.getConexao();
            String query = "SELECT * FROM especie WHERE id_especie = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);
            
            rs = stmt.executeQuery();

            if (rs.next()) {
                Especie p = new Especie();
                p.setIdEspecie(rs.getInt("id_especie"));
                p.setNomeEspecie(rs.getString("nome_especie"));

                return p;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar espécie. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return null;
    }
    
    public boolean update(Especie p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "UPDATE especie"
                    +" SET nome_especie = ? "
                    +" WHERE id_especie = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getNomeEspecie());
            stmt.setInt(2, p.getIdEspecie());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Espécie atualizada com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao atualizar a espécie. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }
    public boolean destroy(Especie p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "DELETE FROM especie WHERE id_especie = ?";                   
            stmt = con.prepareStatement(query);
            stmt.setInt(1, p.getIdEspecie());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Espécie excluída com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao excluir a espécie. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }

}
