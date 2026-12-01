/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TesteRelatorios.java
- Autor     : Otavio Augusto
- Descricao : verificacoes automaticas para relatorios e indicadores (Aula 50).
 */
import java.util.List;

public class TesteRelatorios {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            System.out.println("[OK]   " + descricao);
            passaram++;
        } else {
            System.out.println("[ERRO] " + descricao);
            falharam++;
        }
    }

    public static void main(String[] args) throws Exception {
        LivroDAO livros = new LivroDAO();
        LeitorDAO leitores = new LeitorDAO();
        EmprestimoDAO emprestimos = new EmprestimoDAO();
        RelatorioDAO relatorios = new RelatorioDAO();

        int livrosAntes = relatorios.contarTotalLivros();
        int leitoresAntes = relatorios.contarTotalLeitores();
        int ativosAntes = relatorios.contarEmprestimosAtivos();

        String sufixo = String.valueOf(System.currentTimeMillis() % 100000);
        String titulo = "Livro Relatorio " + sufixo;
        String matricula = "REL-" + sufixo;

        livros.adicionarLivro(titulo, "Turma de PS", 2026);
        int livroId = livros.buscarLivrosPorTitulo(titulo).get(0).getId();

        leitores.adicionarLeitor("Leitor Relatorio", matricula, 3);
        int leitorId = leitores.buscarLeitorPorMatricula(matricula).getId();

        int empId = emprestimos.registrarEmprestimo(livroId, leitorId);

        verificar("1. Incrementa contagem de livros e leitores",
            relatorios.contarTotalLivros() == livrosAntes + 1 &&
            relatorios.contarTotalLeitores() == leitoresAntes + 1);

        verificar("2. Incrementa emprestimos ativos",
            relatorios.contarEmprestimosAtivos() == ativosAntes + 1);

        List<String[]> rankingLivros = relatorios.rankingLivrosMaisEmprestados();
        boolean achouLivroNoRanking = rankingLivros.stream()
            .anyMatch(l -> titulo.equals(l[0]) && "1".equals(l[2]));
        verificar("3. Ranking de livros contabiliza emprestimo", achouLivroNoRanking);

        List<String[]> rankingLeitores = relatorios.rankingLeitoresMaisAtivos();
        boolean achouLeitorNoRanking = rankingLeitores.stream()
            .anyMatch(l -> matricula.equals(l[1]) && "1".equals(l[2]) && "1".equals(l[3]));
        verificar("4. Ranking de leitores contabiliza total e em aberto", achouLeitorNoRanking);

        emprestimos.registrarDevolucao(empId);
        verificar("5. Atualiza emprestimos ativos apos devolucao",
            relatorios.contarEmprestimosAtivos() == ativosAntes);

        emprestimos.excluirEmprestimo(empId);
        livros.excluirLivro(livroId);
        leitores.excluirLeitor(leitorId);

        System.out.println(passaram + " passaram, " + falharam + " falharam.");
        if (falharam > 0) System.exit(1);
    }
}
