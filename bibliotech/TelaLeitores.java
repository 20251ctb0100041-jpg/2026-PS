/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TelaLeitores.java
- Autor     : Otavio Augusto
- Descricao : janela de cadastro e listagem de leitores (Aula 48).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaLeitores extends JFrame {

    private final JTextField campoNome = new JTextField(16);
    private final JTextField campoMatricula = new JTextField(10);
    private final JTextField campoLimite = new JTextField("3", 4);
    private final DefaultTableModel modelo;
    private final JLabel status = new JLabel("Leitores cadastrados: 0");
    private final LeitorDAO dao = new LeitorDAO();

    public TelaLeitores() {
        setTitle("BiblioTech — Leitores");
        setSize(680, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topo.add(new JLabel("Nome:"));
        topo.add(campoNome);
        topo.add(new JLabel("Matrícula:"));
        topo.add(campoMatricula);
        topo.add(new JLabel("Limite:"));
        topo.add(campoLimite);
        JButton botaoCadastrar = new JButton("Cadastrar");
        topo.add(botaoCadastrar);
        add(topo, BorderLayout.NORTH);

        String[] colunas = {"ID", "Nome", "Matrícula", "Limite"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        rodape.add(status, BorderLayout.WEST);
        add(rodape, BorderLayout.SOUTH);

        botaoCadastrar.addActionListener(e -> cadastrar());

        atualizarTabela();
    }

    private void cadastrar() {
        try {
            String nome = campoNome.getText();
            String matricula = campoMatricula.getText();
            int limite = Integer.parseInt(campoLimite.getText().trim());
            dao.adicionarLeitor(nome, matricula, limite);
            campoNome.setText("");
            campoMatricula.setText("");
            campoLimite.setText("3");
            atualizarTabela();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "O limite deve ser um número inteiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (LeitorInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela() {
        try {
            modelo.setRowCount(0);
            List<Leitor> leitores = dao.listarLeitores();
            for (Leitor l : leitores) {
                modelo.addRow(new Object[]{
                    l.getId(),
                    l.getNome(),
                    l.getMatricula(),
                    l.getLimiteEmprestimos()
                });
            }
            status.setText("Leitores cadastrados: " + leitores.size());
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLeitores().setVisible(true));
    }
}
