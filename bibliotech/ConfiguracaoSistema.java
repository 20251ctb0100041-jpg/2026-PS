public final class ConfiguracaoSistema {

    private static final ConfiguracaoSistema INSTANCIA = new ConfiguracaoSistema();
    private final String nome = "BiblioTech — Sistema de Biblioteca";

    private ConfiguracaoSistema() {}

    public static ConfiguracaoSistema getInstancia() {
        return INSTANCIA;
    }

    public String getNome() {
        return nome;
    }
}
