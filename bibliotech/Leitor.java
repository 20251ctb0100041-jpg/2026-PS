/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : Leitor.java
- Autor     : Otavio Augusto
- Descricao : Leitor E UM TIPO DE Usuario: herda id, nome e matricula (Aula 48).
 */
public class Leitor extends Usuario {

    private int limiteEmprestimos;
    private int livrosEmMaos;

    public Leitor(String nome, String matricula, int limiteEmprestimos) {
        super(nome, matricula);
        this.limiteEmprestimos = limiteEmprestimos;
        this.livrosEmMaos = 0;
    }

    public Leitor(int id, String nome, String matricula, int limiteEmprestimos) {
        super(nome, matricula);
        setId(id);
        this.limiteEmprestimos = limiteEmprestimos;
        this.livrosEmMaos = 0;
    }

    public int getLimiteEmprestimos() {
        return limiteEmprestimos;
    }

    public int getLivrosEmMaos() {
        return livrosEmMaos;
    }

    public boolean podePegarEmprestado() {
        return livrosEmMaos < limiteEmprestimos;
    }

    public void pegouLivro() {
        this.livrosEmMaos = this.livrosEmMaos + 1;
    }

    public void devolveuLivro() {
        this.livrosEmMaos = this.livrosEmMaos - 1;
    }

    @Override
    public String toString() {
        return "Leitor " + super.toString() + " - "
                + livrosEmMaos + " de " + limiteEmprestimos + " livros";
    }
}
