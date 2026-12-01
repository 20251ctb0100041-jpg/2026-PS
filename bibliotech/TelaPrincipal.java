/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TelaPrincipal.java
- Autor     : Otavio Augusto
- Descricao : menu principal integrado do sistema BiblioTech (Aula 50).
 */
import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    private final RelatorioDAO relatorioDAO = new RelatorioDAO();
    private final JLabel lblIndicadores = new JLabel("", SwingConstants.CENTER);

    public TelaPrincipal() {
        String nomeSistema = ConfiguracaoSistema.getInstancia().getNome();
        setTitle(nomeSistema);
        setSize(540, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 4, 4));
        cabecalho.setBackground(Color.decode("#0D214F"));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel(nomeSistema, SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel subtitulo = new JLabel("Selecione um módulo para gerenciar a biblioteca", SwingConstants.CENTER);
        subtitulo.setForeground(new Color(210, 222, 245));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        cabecalho.add(titulo);
        cabecalho.add(subtitulo);
        add(cabecalho, BorderLayout.NORTH);

        JPanel gradeBotoes = new JPanel(new GridLayout(2, 2, 12, 12));
        gradeBotoes.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JButton btnLivros = criarBotaoModulo("Livros", "Catálogo, capas e buscas");
        JButton btnLeitores = criarBotaoModulo("Leitores", "Cadastro e limites");
        JButton btnEmprestimos = criarBotaoModulo("Empréstimos", "Retiradas e devoluções");
        JButton btnRelatorios = criarBotaoModulo("Relatórios", "Rankings e indicadores");

        btnLivros.addActionListener(e -> new TelaLivros().setVisible(true));
        btnLeitores.addActionListener(e -> new TelaLeitores().setVisible(true));
        btnEmprestimos.addActionListener(e -> new TelaEmprestimos().setVisible(true));
        btnRelatorios.addActionListener(e -> new TelaRelatorios().setVisible(true));

        gradeBotoes.add(btnLivros);
        gradeBotoes.add(btnLeitores);
        gradeBotoes.add(btnEmprestimos);
        gradeBotoes.add(btnRelatorios);
        add(gradeBotoes, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(8, 8));
        rodape.setBorder(BorderFactory.createEmptyBorder(4, 16, 12, 16));
        JButton btnAtualizar = new JButton("Atualizar Resumo");
        btnAtualizar.addActionListener(e -> atualizarResumo());
        rodape.add(lblIndicadores, BorderLayout.CENTER);
        rodape.add(btnAtualizar, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);

        atualizarResumo();
    }

    private JButton criarBotaoModulo(String titulo, String descricao) {
        JButton btn = new JButton("<html><center><b>" + titulo + "</b><br><small>" + descricao + "</small></center></html>");
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private void atualizarResumo() {
        try {
            lblIndicadores.setText(String.format(
                "Livros: %d  |  Leitores: %d  |  Em aberto: %d",
                relatorioDAO.contarTotalLivros(),
                relatorioDAO.contarTotalLeitores(),
                relatorioDAO.contarEmprestimosAtivos()
            ));
        } catch (PersistenciaException ex) {
            lblIndicadores.setText("Banco indisponível: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
