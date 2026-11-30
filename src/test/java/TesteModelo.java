import java.io.File;
import java.time.LocalDate;

// Testes simples, sem JUnit, para estudar e verificar as regras do PDF.
public class TesteModelo {
    private static int testes = 0;
    private static void conferir(boolean condicao, String nome) {
        if (!condicao) {
            throw new AssertionError(nome);
        }
        testes++;
        System.out.println("OK: " + nome);
    }
    private static boolean igual(double a, double b) {
        return Math.abs(a - b) < 0.000001;
    }
    public static void main(String[] args) throws Exception {
        LocalDate futura = LocalDate.now().plusDays(30);
        DadosSistema dados = new DadosSistema();
        GerenteArmazem gerente = new GerenteArmazem("Gerente Teste", "gerente@teste.com", "123456");
        Cliente cliente = new Cliente("Cliente Teste", "cliente@teste.com", "123456");
        dados.cadastrarUsuario(gerente); dados.cadastrarUsuario(cliente);
        conferir(dados.autenticar("CLIENTE@teste.com", "123456") == cliente, "Login");
        try {
            dados.autenticar("cliente@teste.com", "errada");
            throw new AssertionError("Deveria falhar: " + "Senha errada");
        } catch (IllegalArgumentException erro) {
            conferir(true, "Senha errada");
        }
        try {
            dados.cadastrarUsuario(cliente);
            throw new AssertionError("Deveria falhar: " + "E-mail duplicado");
        } catch (IllegalArgumentException erro) {
            conferir(true, "E-mail duplicado");
        }
        try {
            new Cliente("AB", "sem arroba", "123");
            throw new AssertionError("Deveria falhar: " + "RN01 nome inválido");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 nome inválido");
        }
        try {
            new Cliente("Cliente", "sem arroba", "123456");
            throw new AssertionError("Deveria falhar: " + "RN01 e-mail inválido");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 e-mail inválido");
        }
        try {
            new Cliente("Cliente", "c@teste.com", "123");
            throw new AssertionError("Deveria falhar: " + "RN01 senha curta");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 senha curta");
        }
        Armazem a = new Armazem("Armazém Teste", "Rua Teste", "10", "Belém", 100);
        dados.cadastrarArmazem(gerente, a);
        Produto arroz = new Alimento("Arroz 5 kg", "Grãos", 25, 5, 12, 2, 2, futura, 25, "Grãos", false);
        Produto monitor = new Eletronico("Monitor 24 pol.", "Tela", 800, 4, 3, 1, 5, 110, 12);
        Produto bebida = new Bebida("Suco", "Uva", 10, 1, 4, 2, 1, futura, 5, 1000, false);
        a.adicionarProduto(arroz); a.adicionarProduto(monitor); a.adicionarProduto(bebida);
        conferir(arroz.getCodigo()==1 && monitor.getCodigo()==2 && bebida.getCodigo()==3, "RN02 códigos sequenciais");
        conferir(igual(a.getPesoOcupado(), 76), "RN03 peso total 76 kg");
        try {
            arroz.setNome("AB");
            throw new AssertionError("Deveria falhar: " + "RN01 nome");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 nome");
        }
        conferir(arroz.getNome().equals("Arroz 5 kg"), "RN01 não altera atributo inválido");
        try {
            arroz.setPrecoUnitario(0);
            throw new AssertionError("Deveria falhar: " + "RN01 preço");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 preço");
        }
        try {
            arroz.setPeso(-1);
            throw new AssertionError("Deveria falhar: " + "RN01 peso");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 peso");
        }
        try {
            arroz.setQuantidadeEstoque(-1);
            throw new AssertionError("Deveria falhar: " + "RN01 estoque");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 estoque");
        }
        try {
            arroz.setEstoqueMinimo(-1);
            throw new AssertionError("Deveria falhar: " + "RN01 mínimo");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 mínimo");
        }
        try {
            arroz.setTempoSeparacao(0);
            throw new AssertionError("Deveria falhar: " + "RN01 tempo");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 tempo");
        }
        try {
            ((Bebida) bebida).setVolume(0);
            throw new AssertionError("Deveria falhar: " + "RN01 volume");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 volume");
        }
        try {
            ((Eletronico) monitor).setGarantia(61);
            throw new AssertionError("Deveria falhar: " + "RN01 garantia");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 garantia");
        }
        try {
            ((Eletronico) monitor).setVoltagem(127);
            throw new AssertionError("Deveria falhar: " + "RN01 voltagem");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN01 voltagem");
        }
        try {
            a.adicionarProduto(new Eletronico("Grande", "", 1, 30, 1, 0, 1, 110, 0));
            throw new AssertionError("Deveria falhar: " + "RN03 cadastro acima da capacidade");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN03 cadastro acima da capacidade");
        }
        try {
            a.atualizarProduto(2, new Eletronico("Monitor", "", 800, 50, 3, 1, 5, 110, 12));
            throw new AssertionError("Deveria falhar: " + "RN03 edição acima da capacidade");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN03 edição acima da capacidade");
        }
        try {
            a.reabastecerProduto(2, 10);
            throw new AssertionError("Deveria falhar: " + "RN03 reabastecimento acima da capacidade");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN03 reabastecimento acima da capacidade");
        }
        conferir(igual(a.getPesoOcupado(), 76) && monitor.getQuantidadeEstoque()==3, "RN03 operações recusadas sem alterar estoque");
        try {
            new Alimento("Arroz", "", 25, 5, 1, 0, 2, LocalDate.now().minusDays(1), 25, "Grãos", false);
            throw new AssertionError("Deveria falhar: " + "RN04 validade passada");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN04 validade passada");
        }
        try {
            a.reabastecerProduto(1, 1, LocalDate.now().minusDays(1));
            throw new AssertionError("Deveria falhar: " + "RN04 reabastecimento com validade passada");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN04 reabastecimento com validade passada");
        }
        conferir(igual(arroz.calcularTaxaManuseio(), .5) && igual(monitor.calcularTaxaManuseio(), 40) && igual(bebida.calcularTaxaManuseio(), .3), "RN05 taxas polimórficas");
        conferir(igual(Pedido.calcularTaxaEmbalagem(arroz), 0) && igual(Pedido.calcularTaxaEmbalagem(monitor), 4) && igual(Pedido.calcularTaxaEmbalagem(bebida), 4), "RN06 interface Fragil");
        Pedido p = dados.abrirPedido(cliente, a);
        try {
            p.finalizar();
            throw new AssertionError("Deveria falhar: " + "RN09 pedido vazio");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN09 pedido vazio");
        }
        try {
            p.adicionarItem(arroz, 0);
            throw new AssertionError("Deveria falhar: " + "RN07 quantidade zero");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN07 quantidade zero");
        }
        p.adicionarItem(arroz, 5); p.adicionarItem(arroz, 5); p.adicionarItem(monitor, 2);
        conferir(p.getItens().size()==2 && p.getItens().get(0).getQuantidade()==10, "RN07 itens repetidos somados");
        try {
            p.adicionarItem(arroz, 3);
            throw new AssertionError("Deveria falhar: " + "RN07 soma excede estoque");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN07 soma excede estoque");
        }
        conferir(igual(p.calcularTotal(), 1943) && p.calcularTempoEspera()==30, "RN08 exemplo do professor: R$ 1943 e 30 min");
        monitor.retirarEstoque(2);
        try {
            dados.finalizarPedido(p);
            throw new AssertionError("Deveria falhar: " + "RN09 estoque insuficiente ao finalizar");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN09 estoque insuficiente ao finalizar");
        }
        conferir(arroz.getQuantidadeEstoque()==12 && p.getStatus().equals("ABERTO"), "RN09 nenhum item descontado se outro falhar");
        a.reabastecerProduto(2, 2);
        dados.finalizarPedido(p);
        conferir(arroz.getQuantidadeEstoque()==2 && monitor.getQuantidadeEstoque()==1 && p.getStatus().equals("FINALIZADO"), "RN09 baixa e status");
        conferir(arroz.estoqueBaixo() && monitor.estoqueBaixo(), "RN04 estoque igual ao mínimo");
        try {
            p.adicionarItem(bebida, 1);
            throw new AssertionError("Deveria falhar: " + "RN09 pedido finalizado não pode mudar");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN09 pedido finalizado não pode mudar");
        }
        try {
            p.finalizar();
            throw new AssertionError("Deveria falhar: " + "RN09 não finalizar duas vezes");
        } catch (IllegalArgumentException erro) {
            conferir(true, "RN09 não finalizar duas vezes");
        }
        a.atualizarProduto(2, new Eletronico("Monitor atualizado", "", 900, 4, 1, 1, 7, 220, 24));
        conferir(igual(monitor.getPrecoUnitario(),900) && monitor.getCodigo()==2 && igual(p.calcularTotal(),1943) && p.calcularTempoEspera()==30, "Edição preserva código e histórico do pedido");
        a.reabastecerProduto(1, 1, futura.plusDays(10));
        conferir(((ProdutoPerecivel) arroz).getDataValidade().equals(futura) && arroz.getQuantidadeEstoque()==3, "Sobrecarga de reabastecer e validade mais próxima");
        a.removerProduto(3);
        a.adicionarProduto(new Eletronico("Teclado", "", 80, 1, 1, 0, 1, 110, 12));
        conferir(a.buscarProduto(3)==null && a.buscarProduto(4)!=null, "Remoção sem reutilizar código");
        // Validade passada foi recusada acima. O vencimento após o cadastro
        // pode ser observado no teste manual descrito no README.
        Pedido aberto = dados.abrirPedido(cliente, a);
        aberto.adicionarItem(monitor, 1);
        Produto vazio = new Eletronico("Sem estoque", "", 10, 1, 0, 0, 1, 110, 0);
        a.adicionarProduto(vazio);
        conferir(!a.getProdutosDisponiveis().contains(vazio), "RN04 produto sem estoque oculto");
        a.removerProduto(vazio.getCodigo());
        String arquivo = "teste-armazem-v2.ser";
        if (new File(arquivo).exists()) {
            throw new IllegalArgumentException("Apague ou renomeie o arquivo de teste anterior antes de continuar.");
        }
        conferir(ArquivoDados.carregar(arquivo).getUsuarios().isEmpty(), "RN10 inicia vazio sem arquivo");
        try {
            ArquivoDados.salvar(dados, arquivo);
            DadosSistema carregado = ArquivoDados.carregar(arquivo);
            Armazem a2 = carregado.getArmazens().get(0);
            Cliente c2 = (Cliente) carregado.autenticar("cliente@teste.com", "123456");
            conferir(carregado.getUsuarios().size()==2 && carregado.getPedidos().size()==2 && a2.buscarProduto(2).getQuantidadeEstoque()==1, "RN10 recarrega usuários, produtos, armazéns e pedidos");
            conferir(carregado.abrirPedido(c2, a2).getItens().size()==1 && igual(carregado.getPedidos().get(0).calcularTotal(),1943), "RN10 preserva carrinho aberto e histórico");
            a2.adicionarProduto(new Eletronico("Mouse", "", 20, 1, 1, 0, 1, 110, 0));
            conferir(a2.buscarProduto(6)!=null, "RN10 preserva próximo código");
        } finally { new File(arquivo).delete(); }
        System.out.println("TOTAL: " + testes + " verificações aprovadas.");
    }
}
