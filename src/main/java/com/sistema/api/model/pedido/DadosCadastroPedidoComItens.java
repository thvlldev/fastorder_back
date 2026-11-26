package com.sistema.api.model.pedido;

import java.util.List;

import com.sistema.api.model.cliente.MetodoPagamento;

//DTO do POST de criar pedido com itens. Numero, data, status e total são definidos pelo back.
public record DadosCadastroPedidoComItens(
    int usuarioId,
    int enderecoId,
    MetodoPagamento metodoPagamento,
    List<DadosItemPedido> itens
) {
}
