package com.sistema.api.model.pedido;
import java.time.LocalDateTime;
import java.util.UUID;

import com.sistema.api.model.cliente.MetodoPagamento;
import com.sistema.api.model.endereco.Endereco;
import com.sistema.api.model.usuario.Usuario;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table (name = "pedido")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "pedido_id")
    private UUID id;

    @ManyToOne
    @JoinColumn (name="usuario_id")
    private Usuario usuario;

    @Column(name = "pedido_numero")
    private String numero;

    @Column(name = "pedido_data")
    private LocalDateTime data;

    @Column(name = "pedido_total")
    private double total;

    @Column(name = "pedido_ativo")
    private boolean ativo = true;

    @Enumerated (EnumType.STRING)
    @Column(name = "pedido_status")
    private Status status;

    @ManyToOne
    @JoinColumn (name="endereco_cliente_id")
    private Endereco endereco;

    @Enumerated (EnumType.STRING)
    @Column(name = "pedido_metodo_pagamento")
    private MetodoPagamento metodoPagamento;

    @Column(name = "pedido_taxa_entrega")
    private double taxaEntrega;

    //Construtor do POST de criar pedido com itens: numero, data, status e total vêm do back
    public Pedido(DadosCadastroPedidoComItens dados, Usuario usuario, Endereco endereco, String numero, double taxaEntrega, double total){
        this.usuario = usuario;
        this.endereco = endereco;
        this.metodoPagamento = dados.metodoPagamento();
        this.numero = numero;
        this.data = LocalDateTime.now();
        this.taxaEntrega = taxaEntrega;
        this.total = total;
        this.status = Status.PENDENTE;
    }

    public Pedido(DadosCadastroPedido dados,Usuario usuario){
        this.usuario= usuario;
        this.numero = dados.numero();
        this.data = dados.data();
        this.total = dados.total();
        this.status =dados.status();

    }

    public void atualizarInfoPedido(DadosAtualizacaoPedido dados){
        if(dados.status() != null){
            this.status = dados.status();
        }
    }


    public void excluirLogico() {
        this.ativo = false;
    }


}