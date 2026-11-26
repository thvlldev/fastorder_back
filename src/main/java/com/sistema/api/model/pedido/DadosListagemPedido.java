package com.sistema.api.model.pedido;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.sistema.api.model.ItemPedido.DadosListagemItemPedido;
import com.sistema.api.model.cliente.MetodoPagamento;

//Pedido com os itens dentro
public record DadosListagemPedido(
    UUID id,
    int usuarioId,
    String numero,
    LocalDateTime data,
    Status status,
    MetodoPagamento metodoPagamento,
    DadosEnderecoPedido endereco,
    double taxaEntrega,
    double total,
    List<DadosListagemItemPedido> itens
) {
    public DadosListagemPedido(Pedido pedido, List<DadosListagemItemPedido> itens) {
        this(
            pedido.getId(),
            pedido.getUsuario().getId(),
            pedido.getNumero(),
            pedido.getData(),
            pedido.getStatus(),
            pedido.getMetodoPagamento(),
            pedido.getEndereco() != null ? new DadosEnderecoPedido(pedido.getEndereco()) : null,//pedidos antigos não têm endereço
            pedido.getTaxaEntrega(),
            pedido.getTotal(),
            itens
        );
    }
}
