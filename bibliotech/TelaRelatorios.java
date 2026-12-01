/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TelaRelatorios.java
- Autor     : Otavio Augusto
- Descricao : janela de relatorios gerenciais e rankings do BiblioTech (Aula 50).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaRelatorios extends JFrame {

    private final RelatorioDAO relatorioDAO = new RelatorioDAO();
    private final JLabel lblResumo = new JLabel("Carregando indicadores...");
    private final DefaultTableModel modeloLivros;
    private final DefaultTableModel modeloLeitores;

    public TelaRelatorios() {
        setTitle("BiblioTech — Relatórios Gerenciais");
        setSize(860, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
        lblResumo.setFont(new Font("SansSerif", Font.BOLD, 13));
        JButton btnAtualizar = new JButton("Atualizar Dados");
        topo.add(lblResumo, BorderLayout.CENTER);
        topo.add(btnAtualizar, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        modeloLivros = new DefaultTableModel(new String[]{"Livro", "Autor", "Total Empréstimos"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        modeloLeitores = new DefaultTableModel(new String[]{"Leitor", "Matrícula", "Total", "Em Aberto"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JPanel painelLivros = new JPanel(new BorderLayout(4, 4));
        painelLivros.setBorder(BorderFactory.createTitledBorder("Livros Mais Emprestados"));
        painelLivros.add(new JScrollPane(new JTable(modeloLivros)), BorderLayout.CENTER);

        JPanel painelLeitores = new JPanel(new BorderLayout(4, 4));
        painelLeitores.setBorder(BorderFactory.createTitledBorder("Leitores Mais Ativos"));
        painelLeitores.add(new JScrollPane(new JTable(modeloLeitores)), BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 10));
        centro.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        centro.add(painelLivros);
        centro.add(painelLeitores);
        add(centro, BorderLayout.CENTER);

        btnAtualizar.addActionListener(e -> carregarDados());
        carregarDados();
    }

    private void carregarDados() {
        try {
            int livros = relatorioDAO.contarTotalLivros();
            int leitores = relatorioDAO.contarTotalLeitores();
            int ativos = relatorioDAO.contarEmprestimosAtivos();
            int totalEmp = relatorioDAO.contarTotalEmprestimos();

            lblResumo.setText(String.format(
                "Acervo: %d livro(s)   |   Leitores: %d   |   Empréstimos em aberto: %d   |   Histórico total: %d",
                livros, leitores, ativos, totalEmp
            ));

            modeloLivros.setRowCount(0);
            for (String[] linha : relatorioDAO.rankingLivrosMaisEmprestados()) {
                modeloLivros.addRow(linha);
            }

            modeloLeitores.setRowCount(0);
            for (String[] linha : relatorioDAO.rankingLeitoresMaisAtivos()) {
                modeloLeitores.addRow(linha);
            }
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaRelatorios().setVisible(true));
    }
}
