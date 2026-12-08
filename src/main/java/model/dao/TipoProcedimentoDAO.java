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
import model.bean.TipoProcedimento;

/**
 *
 * @author Aluno
 */
public class TipoProcedimentoDAO {
    public boolean create(TipoProcedimento p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "INSERT INTO tipo_procedimento(nome_procedimento, descricao_procedimento) VALUES (?,?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getNomeProcedimento());
            stmt.setString(2, p.getDescricaoProcedimento());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Tipo de Procedimento cadastrado com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar o tipo de procedimento. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public ArrayList<TipoProcedimento> read() {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<TipoProcedimento> listaTipoProcedimento = new ArrayList<>();

        try {
            con = Conexao.getConexao();
            String query = "SELECT * FROM tipo_procedimento";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                TipoProcedimento p = new TipoProcedimento();
                p.setIdTipoProcedimento(rs.getInt("id_tipo_procedimento"));
                p.setNomeProcedimento(rs.getString("nome_procedimento"));
                p.setDescricaoProcedimento(rs.getString("descricao_procedimento"));

                listaTipoProcedimento.add(p);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar tipos de procedimento. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return listaTipoProcedimento;
    }
    public TipoProcedimento read(int id) {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            con = Conexao.getConexao();
            String query = "SELECT * FROM tipo_procedimento WHERE id_tipo_procedimento = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);
            
            rs = stmt.executeQuery();

            if (rs.next()) {
                TipoProcedimento p = new TipoProcedimento();
                p.setIdTipoProcedimento(rs.getInt("id_tipo_procedimento"));
                p.setNomeProcedimento(rs.getString("nome_procedimento"));
                p.setDescricaoProcedimento(rs.getString("descricao_procedimento"));

                return p;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar tipo de procedimento. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return null;
    }
    
    public boolean update(TipoProcedimento p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "UPDATE tipo_procedimento"
                    +" SET nome_procedimento = ?, descricao_procedimento = ? "
                    +" WHERE id_tipo_procedimento = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getNomeProcedimento());
            stmt.setString(2, p.getDescricaoProcedimento());
            stmt.setInt(3, p.getIdTipoProcedimento());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Tipo de Procedimento atualizado com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao atualizar o tipo de procedimento. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }
    public boolean destroy(TipoProcedimento p) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            con = Conexao.getConexao();
            String query = "DELETE FROM tipo_procedimento WHERE id_tipo_procedimento = ?";                   
            stmt = con.prepareStatement(query);
            stmt.setInt(1, p.getIdTipoProcedimento());
            
            if (stmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum registro foi alterado.");
                return false;
            }
            
            JOptionPane.showMessageDialog(null, "Tipo de Procedimento excluído com sucesso!");
            return true;
        }
        catch(SQLException ex){
            JOptionPane.showMessageDialog(null, "Falha ao excluir o tipo de procedimento. Erro: " + ex.getMessage());
            return false;
        }
        finally{
            Conexao.fecharConexao(con, stmt);
        }
    }

}
