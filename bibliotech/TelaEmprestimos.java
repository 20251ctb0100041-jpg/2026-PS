/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TelaEmprestimos.java
- Autor     : Otavio Augusto
- Descricao : janela de registro de emprestimos e devolucoes (Aula 49).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaEmprestimos extends JFrame {

    private final JComboBox<ItemCombo> comboLivros = new JComboBox<>();
    private final JComboBox<ItemCombo> comboLeitores = new JComboBox<>();
    private final JCheckBox checkApenasAtivos = new JCheckBox("Mostrar apenas em aberto", true);
    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JLabel status = new JLabel("Empréstimos listados: 0");

    private final LivroDAO livroDAO = new LivroDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();
    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

    private static class ItemCombo {
        final int id;
        final String rotulo;

        ItemCombo(int id, String rotulo) {
            this.id = id;
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    public TelaEmprestimos() {
        setTitle("BiblioTech — Empréstimos e Devoluções");
        setSize(820, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topo.add(new JLabel("Livro:"));
        topo.add(comboLivros);
        topo.add(new JLabel("Leitor:"));
        topo.add(comboLeitores);
        JButton botaoEmprestar = new JButton("Registrar Empréstimo");
        JButton botaoDevolver = new JButton("Devolver Selecionado");
        topo.add(botaoEmprestar);
        topo.add(botaoDevolver);
        topo.add(checkApenasAtivos);
        add(topo, BorderLayout.NORTH);

        String[] colunas = {"ID", "Livro", "Leitor", "Empréstimo", "Devolução", "Status"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        rodape.add(status, BorderLayout.WEST);
        add(rodape, BorderLayout.SOUTH);

        botaoEmprestar.addActionListener(e -> emprestar());
        botaoDevolver.addActionListener(e -> devolver());
        checkApenasAtivos.addActionListener(e -> atualizarTabela());

        carregarCombos();
        atualizarTabela();
    }

    private void carregarCombos() {
        try {
            comboLivros.removeAllItems();
            for (Livro l : livroDAO.listarLivros()) {
                comboLivros.addItem(new ItemCombo(l.getId(), l.getId() + " - " + l.getTitulo()));
            }
            comboLeitores.removeAllItems();
            for (Leitor le : leitorDAO.listarLeitores()) {
                comboLeitores.addItem(new ItemCombo(le.getId(), le.getNome() + " (" + le.getMatricula() + ")"));
            }
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void emprestar() {
        ItemCombo livro = (ItemCombo) comboLivros.getSelectedItem();
        ItemCombo leitor = (ItemCombo) comboLeitores.getSelectedItem();
        if (livro == null || leitor == null) {
            JOptionPane.showMessageDialog(this, "Cadastre ao menos um livro e um leitor antes de emprestar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            emprestimoDAO.registrarEmprestimo(livro.id, leitor.id);
            atualizarTabela();
        } catch (EmprestimoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Empréstimo não permitido", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um empréstimo na tabela para devolver.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modelo.getValueAt(linha, 0);
        try {
            emprestimoDAO.registrarDevolucao(id);
            atualizarTabela();
        } catch (EmprestimoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela() {
        try {
            modelo.setRowCount(0);
            List<Emprestimo> lista = emprestimoDAO.listarEmprestimos(checkApenasAtivos.isSelected());
            for (Emprestimo emp : lista) {
                modelo.addRow(new Object[]{
                    emp.getId(),
                    emp.getTituloLivro(),
                    emp.getNomeLeitor(),
                    emp.getDataEmprestimo(),
                    emp.getDataDevolucao() != null ? emp.getDataDevolucao() : "-",
                    emp.isDevolvido() ? "Devolvido" : "Em aberto"
                });
            }
            status.setText("Empréstimos listados: " + lista.size());
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaEmprestimos().setVisible(true));
    }
}
