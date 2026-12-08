package views;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

abstract class TelaCadastro<T> extends JInternalFrame {
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JButton salvar = new JButton("Salvar");
    private final JButton editar = new JButton("Editar");
    private final JButton excluir = new JButton("Excluir");
    private List<T> registros = List.of();
    private T selecionado;

    TelaCadastro(String titulo, String... colunas) {
        super(titulo, true, true, true, true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                selecionarLinha();
            }
        });

        JPanel conteudo = new JPanel(new BorderLayout(0, 8));
        conteudo.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel formulario = new JPanel(new BorderLayout());
        formulario.add(campos, BorderLayout.CENTER);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton limpar = new JButton("Limpar");
        limpar.addActionListener(evento -> limparSelecao());
        salvar.addActionListener(evento -> gravar(false));
        editar.addActionListener(evento -> gravar(true));
        excluir.addActionListener(evento -> excluirSelecionado());
        botoes.add(limpar);
        botoes.add(salvar);
        botoes.add(editar);
        botoes.add(excluir);
        formulario.add(botoes, BorderLayout.SOUTH);
        conteudo.add(formulario, BorderLayout.NORTH);
        JScrollPane lista = new JScrollPane(tabela);
        lista.setPreferredSize(new Dimension(680, 150));
        conteudo.add(lista, BorderLayout.CENTER);
        setContentPane(conteudo);
    }

    final void adicionarCampo(String nome, Component campo) {
        int linha = campos.getComponentCount() / 2;
        GridBagConstraints posicao = new GridBagConstraints();
        posicao.gridy = linha;
        posicao.anchor = GridBagConstraints.NORTHWEST;
        posicao.insets = new Insets(3, 0, 3, 9);
        campos.add(new JLabel(nome), posicao);
        posicao.gridx = 1;
        posicao.weightx = 1;
        posicao.fill = GridBagConstraints.HORIZONTAL;
        campos.add(campo, posicao);
    }

    final void iniciar() {
        limparSelecao();
        atualizarTabela();
        pack();
    }

    final void atualizarTabela() {
        try {
            List<T> atualizados = consultar();
            limparSelecao();
            registros = atualizados;
            modelo.setRowCount(0);
            for (T registro : registros) {
                modelo.addRow(linha(registro));
            }
        } catch (SQLException ex) {
            mostrarErro(ex);
        }
    }

    private void selecionarLinha() {
        int indice = tabela.getSelectedRow();
        if (indice < 0) {
            selecionado = null;
        } else {
            selecionado = registros.get(tabela.convertRowIndexToModel(indice));
            preencher(selecionado);
        }
        atualizarBotoes();
    }

    private void limparSelecao() {
        tabela.clearSelection();
        selecionado = null;
        limparCampos();
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        salvar.setEnabled(selecionado == null);
        editar.setEnabled(selecionado != null);
        excluir.setEnabled(selecionado != null);
    }

    private void gravar(boolean alteracao) {
        try {
            T registro = lerFormulario(selecionado);
            if (alteracao) {
                atualizar(registro);
            } else {
                criar(registro);
            }
            limparSelecao();
            atualizarTabela();
        } catch (SQLException | IllegalArgumentException ex) {
            mostrarErro(ex);
        }
    }

    private void excluirSelecionado() {
        if (selecionado == null || JOptionPane.showConfirmDialog(this,
                "Deseja excluir o registro selecionado?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            remover(selecionado);
            limparSelecao();
            atualizarTabela();
        } catch (SQLException ex) {
            mostrarErro(ex);
        }
    }

    final void mostrarErro(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
    }

    static String obrigatorio(String valor, String campo, int limite) {
        String texto = valor.strip();
        if (texto.isEmpty() || texto.length() > limite) {
            throw new IllegalArgumentException(campo + " deve ter entre 1 e " + limite + " caracteres.");
        }
        return texto;
    }

    static LocalDate data(String valor, String campo) {
        try {
            return LocalDate.parse(valor.strip(), FORMATO_DATA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Informe " + campo + " no formato dd/mm/aaaa.");
        }
    }

    static String formatar(LocalDate data) {
        return FORMATO_DATA.format(data);
    }

    record Opcao<V>(int id, String rotulo, V valor) {
        @Override
        public String toString() {
            return id == 0 ? rotulo : rotulo + " (#" + id + ")";
        }
    }

    static <V> V valor(JComboBox<Opcao<V>> campo, String mensagem) {
        int indice = campo.getSelectedIndex();
        if (indice < 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return campo.getItemAt(indice).valor();
    }

    static void selecionar(JComboBox<? extends Opcao<?>> campo, int id) {
        campo.setSelectedIndex(-1);
        for (int indice = 0; indice < campo.getItemCount(); indice++) {
            if (campo.getItemAt(indice).id() == id) {
                campo.setSelectedIndex(indice);
                return;
            }
        }
    }

    abstract List<T> consultar() throws SQLException;
    abstract Object[] linha(T registro);
    abstract void preencher(T registro);
    abstract void limparCampos();
    abstract T lerFormulario(T selecionado);
    abstract void criar(T registro) throws SQLException;
    abstract void atualizar(T registro) throws SQLException;
    abstract void remover(T registro) throws SQLException;
}
