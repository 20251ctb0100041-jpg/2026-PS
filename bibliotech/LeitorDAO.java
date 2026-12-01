/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : LeitorDAO.java
- Autor     : Otavio Augusto
- Descricao : persistencia de leitores no MariaDB (Aula 48).
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO {

    public boolean existeMatricula(String matricula) {
        String sql = "SELECT COUNT(*) FROM leitores WHERE matricula = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, matricula.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível verificar a matrícula.", e);
        }
    }

    public boolean adicionarLeitor(String nome, String matricula, int limite)
            throws LeitorInvalidoException {
        ValidadorLeitor.validar(nome, matricula, limite);
        if (existeMatricula(matricula)) {
            throw new LeitorInvalidoException("Já existe um leitor cadastrado com a matrícula " + matricula.trim() + ".");
        }
        String sql = "INSERT INTO leitores (nome, matricula, limite_emprestimos) VALUES (?, ?, ?)";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nome.trim());
            comando.setString(2, matricula.trim());
            comando.setInt(3, limite);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível cadastrar o leitor.", e);
        }
    }

    public List<Leitor> listarLeitores() {
        List<Leitor> lista = new ArrayList<>();
        String sql = "SELECT id, nome, matricula, limite_emprestimos FROM leitores ORDER BY nome";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                lista.add(montarLeitor(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os leitores.", e);
        }
        return lista;
    }

    public Leitor buscarLeitorPorId(int id) {
        String sql = "SELECT id, nome, matricula, limite_emprestimos FROM leitores WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return montarLeitor(resultado);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o leitor por ID.", e);
        }
        return null;
    }

    public Leitor buscarLeitorPorMatricula(String matricula) {
        if (matricula == null) return null;
        String sql = "SELECT id, nome, matricula, limite_emprestimos FROM leitores WHERE matricula = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, matricula.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return montarLeitor(resultado);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o leitor pela matrícula.", e);
        }
        return null;
    }

    public boolean excluirLeitor(int id) {
        String sql = "DELETE FROM leitores WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível excluir o leitor.", e);
        }
    }

    private Leitor montarLeitor(ResultSet resultado) throws SQLException {
        return new Leitor(
            resultado.getInt("id"),
            resultado.getString("nome"),
            resultado.getString("matricula"),
            resultado.getInt("limite_emprestimos")
        );
    }
}
