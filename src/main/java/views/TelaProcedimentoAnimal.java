package views;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.bean.Animal;
import model.bean.ProcedimentoAnimal;
import model.bean.TipoProcedimento;
import model.dao.AnimalDAO;
import model.dao.ProcedimentoAnimalDAO;
import model.dao.TipoProcedimentoDAO;

public class TelaProcedimentoAnimal extends TelaCadastro<ProcedimentoAnimal> {
    private final ProcedimentoAnimalDAO dao = new ProcedimentoAnimalDAO();
    private final JComboBox<Opcao<TipoProcedimento>> tipo = new JComboBox<>();
    private final JTextField realizacao = new JTextField();
    private final JTextField proxima = new JTextField();
    private final JTextArea observacao = new JTextArea(2, 20);
    private final JTextField status = new JTextField();
    private final JComboBox<Opcao<Animal>> filtro = new JComboBox<>();
    private final DefaultListModel<Opcao<Animal>> opcoesAnimais = new DefaultListModel<>();
    private final JList<Opcao<Animal>> animais = new JList<>(opcoesAnimais);

    public TelaProcedimentoAnimal() {
        super("Gerenciamento de Procedimentos", "ID", "Tipo", "Realização", "Próxima data",
                "Status", "Animais");
        filtro.addItem(new Opcao<>(0, "Todos os animais", null));
        animais.setVisibleRowCount(3);
        observacao.setLineWrap(true);
        observacao.setWrapStyleWord(true);
        adicionarCampo("Histórico por animal", filtro);
        adicionarCampo("Tipo de procedimento", tipo);
        adicionarCampo("Realização (dd/mm/aaaa)", realizacao);
        adicionarCampo("Próxima data (dd/mm/aaaa)", proxima);
        adicionarCampo("Status", status);
        adicionarCampo("Observação", new JScrollPane(observacao));
        adicionarCampo("Animais (Ctrl + clique para selecionar vários)", new JScrollPane(animais));
        for (TipoProcedimento item : new TipoProcedimentoDAO().read()) {
            tipo.addItem(new Opcao<>(item.getIdTipoProcedimento(), item.getNomeProcedimento(), item));
        }
        try {
            for (Animal item : new AnimalDAO().read()) {
                Opcao<Animal> opcao = new Opcao<>(item.id(), item.nome(), item);
                filtro.addItem(opcao);
                opcoesAnimais.addElement(opcao);
            }
        } catch (SQLException ex) {
            mostrarErro(ex);
        }
        filtro.addActionListener(evento -> atualizarTabela());
        iniciar();
    }

    @Override
    List<ProcedimentoAnimal> consultar() throws SQLException {
        int indice = filtro.getSelectedIndex();
        List<ProcedimentoAnimal> procedimentos = dao.read();
        if (indice <= 0) {
            return procedimentos;
        }
        int id = filtro.getItemAt(indice).id();
        return procedimentos.stream()
                .filter(item -> item.animais().stream().anyMatch(animal -> animal.id() == id))
                .toList();
    }

    @Override
    Object[] linha(ProcedimentoAnimal procedimento) {
        String nomes = procedimento.animais().stream().map(Animal::nome)
                .collect(Collectors.joining(", "));
        return new Object[]{procedimento.id(), procedimento.tipo().getNomeProcedimento(),
            formatar(procedimento.realizacao()), formatar(procedimento.proximaData()),
            procedimento.status(), nomes};
    }

    @Override
    void preencher(ProcedimentoAnimal procedimento) {
        selecionar(tipo, procedimento.tipo().getIdTipoProcedimento());
        realizacao.setText(formatar(procedimento.realizacao()));
        proxima.setText(formatar(procedimento.proximaData()));
        observacao.setText(procedimento.observacao());
        status.setText(procedimento.status());
        int[] indices = IntStream.range(0, opcoesAnimais.size())
                .filter(indice -> procedimento.animais().stream()
                        .anyMatch(animal -> animal.id() == opcoesAnimais.get(indice).id()))
                .toArray();
        animais.setSelectedIndices(indices);
    }

    @Override
    void limparCampos() {
        tipo.setSelectedIndex(-1);
        realizacao.setText("");
        proxima.setText("");
        observacao.setText("");
        status.setText("");
        animais.clearSelection();
    }

    @Override
    ProcedimentoAnimal lerFormulario(ProcedimentoAnimal selecionado) {
        TipoProcedimento tipoSelecionado = valor(tipo, "Cadastre e selecione um tipo de procedimento.");
        LocalDate dataRealizacao = data(realizacao.getText(), "a data de realização");
        LocalDate proximaData = data(proxima.getText(), "a próxima data");
        if (proximaData.isBefore(dataRealizacao)) {
            throw new IllegalArgumentException("A próxima data deve ser igual ou posterior à realização.");
        }
        List<Animal> vinculados = animais.getSelectedValuesList().stream().map(Opcao::valor).toList();
        if (vinculados.isEmpty()) {
            throw new IllegalArgumentException("Selecione pelo menos um animal.");
        }
        String texto = observacao.getText().strip();
        return new ProcedimentoAnimal(selecionado == null ? 0 : selecionado.id(), tipoSelecionado,
                dataRealizacao, proximaData, texto.isEmpty() ? null : texto,
                obrigatorio(status.getText(), "Status", 15), vinculados);
    }

    @Override
    void criar(ProcedimentoAnimal procedimento) throws SQLException {
        dao.create(procedimento);
    }

    @Override
    void atualizar(ProcedimentoAnimal procedimento) throws SQLException {
        dao.update(procedimento);
    }

    @Override
    void remover(ProcedimentoAnimal procedimento) throws SQLException {
        dao.destroy(procedimento);
    }
}
