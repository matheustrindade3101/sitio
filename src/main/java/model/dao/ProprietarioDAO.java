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
import model.bean.Proprietario;

/**
 *
 * @author Aluno
 */
public class ProprietarioDAO {
    public boolean create(Proprietario p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "INSERT INTO proprietario(nome_proprietario, email_proprietario) VALUES (?,?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getNomeProprietario());
            stmt.setString(2, p.getEmailProprietario());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Proprietário cadastrado com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar o proprietário. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public ArrayList<Proprietario> read() {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Proprietario> listaProprietario = new ArrayList<>();

        try {
            con = Conexao.getConexao();
            String query = "SELECT * FROM proprietario";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Proprietario p = new Proprietario();
                p.setIdProprietario(rs.getInt("id_proprietario"));
                p.setNomeProprietario(rs.getString("nome_proprietario"));
                p.setEmailProprietario(rs.getString("email_proprietario"));

                listaProprietario.add(p);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar proprietários. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return listaProprietario;
    }
    public Proprietario read(int id) {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            con = Conexao.getConexao();
            String query = "SELECT * FROM proprietario WHERE id_proprietario = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);
            
            rs = stmt.executeQuery();

            if (rs.next()) {
                Proprietario p = new Proprietario();
                p.setIdProprietario(rs.getInt("id_proprietario"));
                p.setNomeProprietario(rs.getString("nome_proprietario"));
                p.setEmailProprietario(rs.getString("email_proprietario"));

                return p;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar proprietário. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return null;
    }
    
    public boolean update(Proprietario p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "UPDATE proprietario"
                    +" SET nome_proprietario = ?, email_proprietario = ? "
                    +" WHERE id_proprietario = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getNomeProprietario());
            stmt.setString(2, p.getEmailProprietario());
            stmt.setInt(3, p.getIdProprietario());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Proprietário atualizado com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao atualizar o proprietário. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }
    public boolean destroy(Proprietario p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "DELETE FROM proprietario WHERE id_proprietario = ?";                   
            stmt = con.prepareStatement(query);
            stmt.setInt(1, p.getIdProprietario());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Proprietário excluído com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao excluir o proprietário. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }

}
