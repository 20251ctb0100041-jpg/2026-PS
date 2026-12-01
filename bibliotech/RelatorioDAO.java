/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : RelatorioDAO.java
- Autor     : Otavio Augusto
- Descricao : consultas agregadas e relatorios gerenciais do BiblioTech (Aula 50).
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    public int contarTotalLivros() {
        return executarContagem("SELECT COUNT(*) FROM livros");
    }

    public int contarTotalLeitores() {
        return executarContagem("SELECT COUNT(*) FROM leitores");
    }

    public int contarEmprestimosAtivos() {
        return executarContagem("SELECT COUNT(*) FROM emprestimos WHERE devolvido = FALSE");
    }

    public int contarTotalEmprestimos() {
        return executarContagem("SELECT COUNT(*) FROM emprestimos");
    }

    private int executarContagem(String sql) {
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível gerar o indicador numérico.", e);
        }
    }

    public List<String[]> rankingLivrosMaisEmprestados() {
        List<String[]> linhas = new ArrayList<>();
        String sql = "SELECT l.titulo, l.autor, COUNT(e.id) AS total " +
                     "FROM livros l " +
                     "LEFT JOIN emprestimos e ON e.livro_id = l.id " +
                     "GROUP BY l.id, l.titulo, l.autor " +
                     "ORDER BY total DESC, l.titulo ASC";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                linhas.add(new String[]{
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    String.valueOf(rs.getInt("total"))
                });
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível gerar o ranking de livros.", e);
        }
        return linhas;
    }

    public List<String[]> rankingLeitoresMaisAtivos() {
        List<String[]> linhas = new ArrayList<>();
        String sql = "SELECT le.nome, le.matricula, " +
                     "COUNT(e.id) AS total, " +
                     "SUM(CASE WHEN e.devolvido = FALSE THEN 1 ELSE 0 END) AS em_aberto " +
                     "FROM leitores le " +
                     "LEFT JOIN emprestimos e ON e.leitor_id = le.id " +
                     "GROUP BY le.id, le.nome, le.matricula " +
                     "ORDER BY total DESC, le.nome ASC";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                linhas.add(new String[]{
                    rs.getString("nome"),
                    rs.getString("matricula"),
                    String.valueOf(rs.getInt("total")),
                    String.valueOf(rs.getInt("em_aberto"))
                });
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível gerar o ranking de leitores.", e);
        }
        return linhas;
    }
}
