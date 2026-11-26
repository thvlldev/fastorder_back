package com.sistema.api.model.pedido;

import com.sistema.api.model.endereco.Endereco;

//Endereço de entrega dentro do pedido, sem o usuario (pra não devolver o hash_senha)
public record DadosEnderecoPedido(
    int id,
    String logradouro,
    String numero,
    String complemento
) {
    public DadosEnderecoPedido(Endereco endereco) {
        this(endereco.getId(), endereco.getLogradouro(), endereco.getNumero(), endereco.getComplemento());
    }
}
