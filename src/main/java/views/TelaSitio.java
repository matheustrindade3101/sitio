package views;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.bean.Proprietario;
import model.bean.Sitio;
import model.dao.ProprietarioDAO;
import model.dao.SitioDAO;

public class TelaSitio extends TelaCadastro<Sitio> {
    private final SitioDAO dao = new SitioDAO();
    private final JTextField nome = new JTextField();
    private final JTextField localizacao = new JTextField();
    private final JComboBox<Opcao<Proprietario>> proprietario = new JComboBox<>();

    public TelaSitio() {
        super("Gerenciamento de Sítios", "ID", "Nome", "Localização", "Proprietário");
        adicionarCampo("Nome", nome);
        adicionarCampo("Localização", localizacao);
        adicionarCampo("Proprietário", proprietario);
        for (Proprietario item : new ProprietarioDAO().read()) {
            proprietario.addItem(new Opcao<>(item.getIdProprietario(), item.getNomeProprietario(), item));
        }
        iniciar();
    }

    @Override
    List<Sitio> consultar() throws SQLException {
        return dao.read();
    }

    @Override
    Object[] linha(Sitio sitio) {
        return new Object[]{sitio.id(), sitio.nome(), sitio.localizacao(),
            sitio.proprietario().getNomeProprietario()};
    }

    @Override
    void preencher(Sitio sitio) {
        nome.setText(sitio.nome());
        localizacao.setText(sitio.localizacao());
        selecionar(proprietario, sitio.proprietario().getIdProprietario());
    }

    @Override
    void limparCampos() {
        nome.setText("");
        localizacao.setText("");
        proprietario.setSelectedIndex(-1);
    }

    @Override
    Sitio lerFormulario(Sitio selecionado) {
        return new Sitio(selecionado == null ? 0 : selecionado.id(),
                obrigatorio(nome.getText(), "Nome", 45),
                obrigatorio(localizacao.getText(), "Localização", 45),
                valor(proprietario, "Cadastre e selecione um proprietário."));
    }

    @Override
    void criar(Sitio sitio) throws SQLException {
        dao.create(sitio);
    }

    @Override
    void atualizar(Sitio sitio) throws SQLException {
        dao.update(sitio);
    }

    @Override
    void remover(Sitio sitio) throws SQLException {
        dao.destroy(sitio);
    }
}
