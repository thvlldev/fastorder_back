package com.sistema.api.model.ItemPedido;

public record DadosListagemItemPedido(
    int produtoId,
    String nome,
    String imagem,
    int quantidade,
    double preco_unitario,
    String observacao
) {
    public DadosListagemItemPedido(ItemPedido item) {
        this(
            item.getProduto().getId(),
            item.getProduto().getNome(),
            item.getProduto().getImagem(),
            item.getQuantidade(),
            item.getPreco_unitario(),
            item.getObservacao()
        );
    }
}
