/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : ValidadorLeitor.java
- Autor     : Otavio Augusto
- Descricao : regras de validacao para cadastro de leitores (Aula 48).
 */
public class ValidadorLeitor {

    public static void validar(String nome, String matricula, int limite)
            throws LeitorInvalidoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new LeitorInvalidoException("O nome do leitor é obrigatório.");
        }
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new LeitorInvalidoException("A matrícula do leitor é obrigatória.");
        }
        if (limite < 1 || limite > 10) {
            throw new LeitorInvalidoException("O limite de empréstimos deve ser entre 1 e 10.");
        }
    }
}
