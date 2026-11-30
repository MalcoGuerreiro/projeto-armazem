import java.io.Serializable;
import java.util.ArrayList;

public class DadosSistema implements Serializable {
    private ArrayList<Usuario> usuarios = new ArrayList<Usuario>();
    private ArrayList<Armazem> armazens = new ArrayList<Armazem>();
    private ArrayList<Pedido> pedidos = new ArrayList<Pedido>();

    public DadosSistema() {
    }

    public DadosSistema(Usuario usuario) {
        cadastrarUsuario(usuario);
    }

    public ArrayList<Usuario> getUsuarios() {
        return new ArrayList<Usuario>(usuarios);
    }

    public ArrayList<Armazem> getArmazens() {
        return new ArrayList<Armazem>(armazens);
    }

    public ArrayList<Pedido> getPedidos() {
        return new ArrayList<Pedido>(pedidos);
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário inválido.");
        }
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                throw new IllegalArgumentException("E-mail já cadastrado.");
            }
        }
        usuarios.add(usuario);
    }

    public Usuario autenticar(String email, String senha) {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.conferirSenha(senha)) {
                return u;
            }
        }
        throw new IllegalArgumentException("E-mail ou senha incorretos.");
    }

    public void cadastrarArmazem(GerenteArmazem gerente, Armazem armazem) {
        if (!usuarios.contains(gerente) || armazem == null || gerente.getArmazem() != null || armazens.contains(armazem)) {
            throw new IllegalArgumentException("Gerente ou armazém inválido, ou gerente já possui armazém.");
        }
        gerente.setArmazem(armazem);
        armazens.add(armazem);
    }

    public Pedido abrirPedido(Cliente cliente, Armazem armazem) {
        if (!usuarios.contains(cliente) || !armazens.contains(armazem)) {
            throw new IllegalArgumentException("Cliente ou armazém inválido.");
        }
        for (Pedido p : pedidos) {
            if (p.getCliente() == cliente && p.getArmazem() == armazem && p.getStatus().equals("ABERTO")) {
                return p;
            }
        }
        Pedido novo = new Pedido(cliente, armazem);
        pedidos.add(novo);
        return novo;
    }

    public void finalizarPedido(Pedido pedido) {
        if (pedido == null || !usuarios.contains(pedido.getCliente()) || !armazens.contains(pedido.getArmazem())) {
            throw new IllegalArgumentException("Pedido inválido.");
        }
        pedido.finalizar();
        if (!pedidos.contains(pedido)) {
            pedidos.add(pedido);
        }
    }
}
