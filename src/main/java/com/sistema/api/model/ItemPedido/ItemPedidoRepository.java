package com.sistema.api.model.ItemPedido;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido,ItemPedidoId> {

    List<ItemPedido> findByPedidoId(UUID pedidoId);

    
    
}
