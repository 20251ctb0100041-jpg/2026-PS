/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TesteEmprestimos.java
- Autor     : Otavio Augusto
- Descricao : verificacoes automaticas para emprestimos e devolucoes (Aula 49).
 */
public class TesteEmprestimos {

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
        LivroDAO livroDAO = new LivroDAO();
        LeitorDAO leitorDAO = new LeitorDAO();
        EmprestimoDAO empDAO = new EmprestimoDAO();

        String sufixo = String.valueOf(System.currentTimeMillis() % 100000);
        String titulo1 = "Livro Teste Emp 1 - " + sufixo;
        String titulo2 = "Livro Teste Emp 2 - " + sufixo;
        String mat1 = "EMP-L1-" + sufixo;
        String mat2 = "EMP-L2-" + sufixo;

        livroDAO.adicionarLivro(titulo1, "Autor Teste", 2026);
        livroDAO.adicionarLivro(titulo2, "Autor Teste", 2026);
        int livro1Id = livroDAO.buscarLivrosPorTitulo(titulo1).get(0).getId();
        int livro2Id = livroDAO.buscarLivrosPorTitulo(titulo2).get(0).getId();

        leitorDAO.adicionarLeitor("Leitor Limite 1", mat1, 1);
        leitorDAO.adicionarLeitor("Leitor Normal", mat2, 3);
        int leitor1Id = leitorDAO.buscarLeitorPorMatricula(mat1).getId();
        int leitor2Id = leitorDAO.buscarLeitorPorMatricula(mat2).getId();

        // 1. Registra emprestimo valido
        int emp1Id = empDAO.registrarEmprestimo(livro1Id, leitor1Id);
        verificar("1. Registra emprestimo valido", emp1Id > 0 && empDAO.livroEstaEmprestado(livro1Id));

        // 2. Bloqueia emprestimo de livro ja emprestado
        boolean bloqueouLivroOcupado = false;
        try {
            empDAO.registrarEmprestimo(livro1Id, leitor2Id);
        } catch (EmprestimoInvalidoException e) {
            bloqueouLivroOcupado = true;
        }
        verificar("2. Bloqueia emprestimo de livro ja emprestado", bloqueouLivroOcupado);

        // 3. Bloqueia emprestimo acima do limite do leitor
        boolean bloqueouLimite = false;
        try {
            empDAO.registrarEmprestimo(livro2Id, leitor1Id);
        } catch (EmprestimoInvalidoException e) {
            bloqueouLimite = true;
        }
        verificar("3. Bloqueia emprestimo acima do limite do leitor", bloqueouLimite);

        // 4. Registra devolucao e libera livro e limite
        boolean devolveu = empDAO.registrarDevolucao(emp1Id);
        verificar("4. Registra devolucao e libera o livro", devolveu && !empDAO.livroEstaEmprestado(livro1Id));

        // 5. Bloqueia devolucao duplicada
        boolean bloqueouDevDuplicada = false;
        try {
            empDAO.registrarDevolucao(emp1Id);
        } catch (EmprestimoInvalidoException e) {
            bloqueouDevDuplicada = true;
        }
        verificar("5. Bloqueia devolucao duplicada", bloqueouDevDuplicada);

        // 6. Permite novo emprestimo apos devolucao
        int emp2Id = empDAO.registrarEmprestimo(livro1Id, leitor1Id);
        verificar("6. Permite novo emprestimo apos devolucao", emp2Id > 0);

        // Limpeza dos registros de teste
        empDAO.excluirEmprestimo(emp2Id);
        empDAO.excluirEmprestimo(emp1Id);
        livroDAO.excluirLivro(livro1Id);
        livroDAO.excluirLivro(livro2Id);
        leitorDAO.excluirLeitor(leitor1Id);
        leitorDAO.excluirLeitor(leitor2Id);

        System.out.println(passaram + " passaram, " + falharam + " falharam.");
        if (falharam > 0) System.exit(1);
    }
}
