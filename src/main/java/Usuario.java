import java.io.Serializable;

public abstract class Usuario implements Serializable {
    private String nome;
    private String email;
    private String senha;

    public Usuario() {
        this("Usuário", "usuario@exemplo.com", "123456");
    }

    public Usuario(String nome, String email, String senha) {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("Nome: mínimo de 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("E-mail deve conter @.");
        }
        this.email = email.trim();
    }
    // Projeto local didático: use apenas senhas fictícias.
    public void setSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("Senha: mínimo de 6 caracteres.");
        }
        this.senha = senha;
    }

    public boolean conferirSenha(String senha) {
        return this.senha.equals(senha);
    }

    public abstract String getPerfil();
}
