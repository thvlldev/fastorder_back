package com.sistema.api.model.endereco;

//Endereço sem o usuario dentro (pra não devolver o hash_senha), mesmo formato do DadosEnderecoPedido
public record DadosListagemEndereco(
    int id,
    String logradouro,
    String numero,
    String complemento
) {
    public DadosListagemEndereco(Endereco endereco) {
        this(endereco.getId(), endereco.getLogradouro(), endereco.getNumero(), endereco.getComplemento());
    }
}
