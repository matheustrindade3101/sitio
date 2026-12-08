package views;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.bean.Animal;
import model.bean.Especie;
import model.bean.Sitio;
import model.dao.AnimalDAO;
import model.dao.EspecieDAO;
import model.dao.SitioDAO;

public class TelaAnimal extends TelaCadastro<Animal> {
    private final AnimalDAO dao = new AnimalDAO();
    private final JTextField nome = new JTextField();
    private final JTextField nascimento = new JTextField();
    private final JTextField sexo = new JTextField();
    private final JComboBox<Opcao<Sitio>> sitio = new JComboBox<>();
    private final JComboBox<Opcao<Especie>> especie = new JComboBox<>();

    public TelaAnimal() {
        super("Gerenciamento de Animais", "ID", "Nome", "Nascimento", "Sexo", "Sítio", "Espécie");
        adicionarCampo("Nome", nome);
        adicionarCampo("Nascimento (dd/mm/aaaa)", nascimento);
        adicionarCampo("Sexo", sexo);
        adicionarCampo("Sítio", sitio);
        adicionarCampo("Espécie", especie);
        try {
            for (Sitio item : new SitioDAO().read()) {
                sitio.addItem(new Opcao<>(item.id(), item.nome(), item));
            }
            for (Especie item : new EspecieDAO().read()) {
                especie.addItem(new Opcao<>(item.getIdEspecie(), item.getNomeEspecie(), item));
            }
        } catch (SQLException ex) {
            mostrarErro(ex);
        }
        iniciar();
    }

    @Override
    List<Animal> consultar() throws SQLException {
        return dao.read();
    }

    @Override
    Object[] linha(Animal animal) {
        return new Object[]{animal.id(), animal.nome(), formatar(animal.nascimento()),
            animal.sexo(), animal.sitio().nome(), animal.especie().getNomeEspecie()};
    }

    @Override
    void preencher(Animal animal) {
        nome.setText(animal.nome());
        nascimento.setText(formatar(animal.nascimento()));
        sexo.setText(animal.sexo());
        selecionar(sitio, animal.sitio().id());
        selecionar(especie, animal.especie().getIdEspecie());
    }

    @Override
    void limparCampos() {
        nome.setText("");
        nascimento.setText("");
        sexo.setText("");
        sitio.setSelectedIndex(-1);
        especie.setSelectedIndex(-1);
    }

    @Override
    Animal lerFormulario(Animal selecionado) {
        return new Animal(selecionado == null ? 0 : selecionado.id(),
                obrigatorio(nome.getText(), "Nome", 45),
                data(nascimento.getText(), "a data de nascimento"),
                obrigatorio(sexo.getText(), "Sexo", 10),
                valor(sitio, "Cadastre e selecione um sítio."),
                valor(especie, "Cadastre e selecione uma espécie."));
    }

    @Override
    void criar(Animal animal) throws SQLException {
        dao.create(animal);
    }

    @Override
    void atualizar(Animal animal) throws SQLException {
        dao.update(animal);
    }

    @Override
    void remover(Animal animal) throws SQLException {
        dao.destroy(animal);
    }
}
