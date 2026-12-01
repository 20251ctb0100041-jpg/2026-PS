/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : EmprestimoInvalidoException.java
- Autor     : Otavio Augusto
- Descricao : excecao para regras de negocio de emprestimos e devolucoes (Aula 49).
 */
public class EmprestimoInvalidoException extends Exception {
    public EmprestimoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
