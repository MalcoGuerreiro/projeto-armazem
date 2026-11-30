public interface GerenciavelEstoque {
    void adicionarProduto(Produto produto);
    void atualizarProduto(int codigo, Produto novosDados);
    void removerProduto(int codigo);
    Produto buscarProduto(int codigo);
}
