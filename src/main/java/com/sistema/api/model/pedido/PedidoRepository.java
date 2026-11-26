package com.sistema.api.model.pedido;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, UUID>{

    List<Pedido> findByUsuarioIdAndAtivoTrueOrderByDataDesc(int usuarioId);

}