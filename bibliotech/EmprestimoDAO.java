/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : EmprestimoDAO.java
- Autor     : Otavio Augusto
- Descricao : persistencia e regras de negocio para emprestimos e devolucoes (Aula 49).
 */
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    private final LivroDAO livroDAO = new LivroDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();

    public boolean livroEstaEmprestado(int livroId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND devolvido = FALSE";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, livroId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível verificar a disponibilidade do livro.", e);
        }
    }

    public int contarEmprestimosAtivosDoLeitor(int leitorId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE leitor_id = ? AND devolvido = FALSE";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, leitorId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível contar os empréstimos ativos do leitor.", e);
        }
    }

    public int registrarEmprestimo(int livroId, int leitorId) throws EmprestimoInvalidoException {
        Livro livro = livroDAO.buscarLivroPorId(livroId);
        if (livro == null) {
            throw new EmprestimoInvalidoException("Livro não encontrado (ID " + livroId + ").");
        }
        Leitor leitor = leitorDAO.buscarLeitorPorId(leitorId);
        if (leitor == null) {
            throw new EmprestimoInvalidoException("Leitor não encontrado (ID " + leitorId + ").");
        }
        if (livroEstaEmprestado(livroId)) {
            throw new EmprestimoInvalidoException("O livro '" + livro.getTitulo() + "' já está emprestado.");
        }
        int ativos = contarEmprestimosAtivosDoLeitor(leitorId);
        if (ativos >= leitor.getLimiteEmprestimos()) {
            throw new EmprestimoInvalidoException(
                "O leitor '" + leitor.getNome() + "' atingiu o limite de " + leitor.getLimiteEmprestimos() + " empréstimo(s)."
            );
        }

        String sql = "INSERT INTO emprestimos (livro_id, leitor_id, data_emprestimo, devolvido) VALUES (?, ?, ?, FALSE)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, livroId);
            stmt.setInt(2, leitorId);
            stmt.setDate(3, Date.valueOf(LocalDate.now()));
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return -1;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar o empréstimo.", e);
        }
    }

    public boolean registrarDevolucao(int emprestimoId) throws EmprestimoInvalidoException {
        String buscaSql = "SELECT devolvido FROM emprestimos WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement busca = conn.prepareStatement(buscaSql)) {
            busca.setInt(1, emprestimoId);
            try (ResultSet rs = busca.executeQuery()) {
                if (!rs.next()) {
                    throw new EmprestimoInvalidoException("Empréstimo não encontrado (ID " + emprestimoId + ").");
                }
                if (rs.getBoolean("devolvido")) {
                    throw new EmprestimoInvalidoException("Este empréstimo já foi devolvido.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível consultar o empréstimo.", e);
        }

        String sql = "UPDATE emprestimos SET devolvido = TRUE, data_devolucao = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setInt(2, emprestimoId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar a devolução.", e);
        }
    }

    public List<Emprestimo> listarEmprestimos(boolean apenasAtivos) {
        List<Emprestimo> lista = new ArrayList<>();
        String sql = "SELECT e.id, e.livro_id, e.leitor_id, l.titulo AS titulo_livro, " +
                     "le.nome AS nome_leitor, e.data_emprestimo, e.data_devolucao, e.devolvido " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores le ON le.id = e.leitor_id " +
                     (apenasAtivos ? "WHERE e.devolvido = FALSE " : "") +
                     "ORDER BY e.id DESC";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Date dtEmp = rs.getDate("data_emprestimo");
                Date dtDev = rs.getDate("data_devolucao");
                lista.add(new Emprestimo(
                    rs.getInt("id"),
                    rs.getInt("livro_id"),
                    rs.getInt("leitor_id"),
                    rs.getString("titulo_livro"),
                    rs.getString("nome_leitor"),
                    dtEmp != null ? dtEmp.toLocalDate() : null,
                    dtDev != null ? dtDev.toLocalDate() : null,
                    rs.getBoolean("devolvido")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os empréstimos.", e);
        }
        return lista;
    }

    public boolean excluirEmprestimo(int id) {
        String sql = "DELETE FROM emprestimos WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível excluir o empréstimo.", e);
        }
    }
}
