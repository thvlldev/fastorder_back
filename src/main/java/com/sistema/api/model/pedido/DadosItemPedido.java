package com.sistema.api.model.pedido;

//Item que o app manda dentro do POST de criar pedido com itens
public record DadosItemPedido(
    int produtoId,
    int quantidade,
    String observacao
) {
}
