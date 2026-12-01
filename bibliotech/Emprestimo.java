/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : Emprestimo.java
- Autor     : Otavio Augusto
- Descricao : modelo de emprestimo com suporte em memoria e MariaDB (Aula 49).
 */
import java.time.LocalDate;

public class Emprestimo {

    private int id;
    private int livroId;
    private int leitorId;
    private String tituloLivro;
    private String nomeLeitor;
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucaoPrevista;
    private LocalDate dataDevolucao;
    private boolean devolvido;
    private boolean ativo;

    // Atributos da versao em memoria (Aula 38)
    private Livro livro;
    private Leitor leitor;

    public Emprestimo(Livro livro, Leitor leitor) {
        this.livro = livro;
        this.leitor = leitor;
        if (livro != null) {
            this.livroId = livro.getId();
            this.tituloLivro = livro.getTitulo();
        }
        if (leitor != null) {
            this.leitorId = leitor.getId();
            this.nomeLeitor = leitor.getNome();
        }
        this.dataEmprestimo = LocalDate.now();
        this.dataDevolucaoPrevista = this.dataEmprestimo.plusDays(7);
        this.ativo = false;
        this.devolvido = false;
    }

    public Emprestimo(int id, int livroId, int leitorId, String tituloLivro, String nomeLeitor,
                      LocalDate dataEmprestimo, LocalDate dataDevolucao, boolean devolvido) {
        this.id = id;
        this.livroId = livroId;
        this.leitorId = leitorId;
        this.tituloLivro = tituloLivro;
        this.nomeLeitor = nomeLeitor;
        this.dataEmprestimo = dataEmprestimo;
        this.dataDevolucaoPrevista = (dataEmprestimo != null) ? dataEmprestimo.plusDays(7) : null;
        this.dataDevolucao = dataDevolucao;
        this.devolvido = devolvido;
        this.ativo = !devolvido;
    }

    // Metodos originais de dominio em memoria (Aulas 38-41)
    public boolean realizarEmprestimo() {
        if (ativo || livro == null || leitor == null) return false;
        if (!livro.isDisponivel() || !leitor.podePegarEmprestado()) return false;
        livro.emprestar();
        leitor.pegouLivro();
        this.ativo = true;
        this.devolvido = false;
        return true;
    }

    public boolean registrarDevolucao() {
        if (!ativo) return false;
        if (livro != null) livro.devolver();
        if (leitor != null) leitor.devolveuLivro();
        this.ativo = false;
        this.devolvido = true;
        this.dataDevolucao = LocalDate.now();
        return true;
    }

    public boolean estaAtivo() {
        return ativo && !devolvido;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLivroId() { return livroId; }
    public int getLeitorId() { return leitorId; }

    public String getTituloLivro() { return tituloLivro; }
    public String getNomeLeitor() { return nomeLeitor; }

    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataDevolucaoPrevista() { return dataDevolucaoPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }

    public boolean isDevolvido() { return devolvido; }
    public boolean isAtivo() { return estaAtivo(); }

    public Livro getLivro() { return livro; }
    public Leitor getLeitor() { return leitor; }

    @Override
    public String toString() {
        String estado = devolvido ? "devolvido em " + dataDevolucao : "em aberto desde " + dataEmprestimo;
        return "Empréstimo #" + id + ": " + tituloLivro + " -> " + nomeLeitor + " (" + estado + ")";
    }
}
