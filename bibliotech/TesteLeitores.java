/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TesteLeitores.java
- Autor     : Otavio Augusto
- Descricao : 7 verificacoes automaticas para leitores (Aula 48).
 */
public class TesteLeitores {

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

    public static void main(String[] args) {
        LeitorDAO dao = new LeitorDAO();
        String matTeste = "TESTE-48-" + (System.currentTimeMillis() % 100000);

        // 1. Rejeita nome vazio
        boolean rejeitouNomeVazio = false;
        try {
            dao.adicionarLeitor("   ", matTeste, 3);
        } catch (LeitorInvalidoException e) {
            rejeitouNomeVazio = true;
        }
        verificar("1. Rejeita nome vazio", rejeitouNomeVazio);

        // 2. Rejeita matricula vazia
        boolean rejeitouMatVazia = false;
        try {
            dao.adicionarLeitor("Ana Teste", "", 3);
        } catch (LeitorInvalidoException e) {
            rejeitouMatVazia = true;
        }
        verificar("2. Rejeita matricula vazia", rejeitouMatVazia);

        // 3. Rejeita limite fora de 1..10
        boolean rejeitouLimite = false;
        try {
            dao.adicionarLeitor("Ana Teste", matTeste, 0);
        } catch (LeitorInvalidoException e) {
            rejeitouLimite = true;
        }
        verificar("3. Rejeita limite invalido", rejeitouLimite);

        // 4. Cadastra leitor valido
        boolean cadastrou = false;
        try {
            cadastrou = dao.adicionarLeitor("Ana Teste Aula 48", matTeste, 4);
        } catch (LeitorInvalidoException e) {
            cadastrou = false;
        }
        verificar("4. Cadastra leitor valido", cadastrou);

        // 5. Rejeita matricula duplicada
        boolean rejeitouDuplicada = false;
        try {
            dao.adicionarLeitor("Outro Nome", matTeste, 2);
        } catch (LeitorInvalidoException e) {
            rejeitouDuplicada = true;
        }
        verificar("5. Rejeita matricula duplicada", rejeitouDuplicada);

        // 6. Busca leitor pela matricula
        Leitor encontrado = dao.buscarLeitorPorMatricula(matTeste);
        verificar("6. Busca leitor pela matricula",
            encontrado != null && "Ana Teste Aula 48".equals(encontrado.getNome()) && encontrado.getLimiteEmprestimos() == 4);

        // 7. Exclui o leitor de teste
        boolean excluiu = (encontrado != null) && dao.excluirLeitor(encontrado.getId());
        verificar("7. Exclui leitor de teste", excluiu && dao.buscarLeitorPorMatricula(matTeste) == null);

        System.out.println(passaram + " passaram, " + falharam + " falharam.");
        if (falharam > 0) System.exit(1);
    }
}
