package com.sistema.api.controller;

import java.util.List;
import java.util.UUID;

import com.sistema.api.model.usuario.UsuarioRepository;
import com.sistema.api.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import com.sistema.api.model.pedido.*;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("pedido")
public class PedidoController {

    @Autowired
    public PedidoRepository pedidoRepository;

    @Autowired
    public UsuarioRepository usuarioRepository;

    @Autowired
    public PedidoService pedidoService;
    //CRUD

    //POST(Criar Pedidos)

    @PostMapping("/criar-pedido")
    @Transactional
    public void cadastrarPedido(@RequestBody DadosCadastroPedido dados) {
        var usuario = usuarioRepository.getReferenceById(dados.usuarioId());
        pedidoRepository.save(new Pedido(dados,usuario));
    }

    //POST(Criar Pedido com itens) - o back define numero, data, status e total
    @PostMapping("/criar-pedido-com-itens")
    public DadosListagemPedido cadastrarPedidoComItens(@RequestBody DadosCadastroPedidoComItens dados) {
        return pedidoService.criarPedidoComItens(dados);
    }

    //GET(Ler Pedidos)
    @GetMapping("/listar-pedidos")
    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }

    //GET(Ler Pedido por ID, com os itens dentro)
    @GetMapping("/buscar-pedido/{id}")
    public DadosListagemPedido buscarPorId(@PathVariable UUID id) {
        return pedidoService.buscarPorId(id);
    }

    //GET(Ler Pedidos do usuario, não excluídos, mais recentes primeiro, com os itens dentro)
    @GetMapping("/listar-pedidos-usuario/{usuarioId}")
    public List<DadosListagemPedido> listarPorUsuario(@PathVariable int usuarioId) {
        return pedidoService.listarPorUsuario(usuarioId);
    }

    //PUT(Atualizar Pedidos)
    @PutMapping("/atualizar-pedido")
    @Transactional
    public void atualizar(@RequestBody DadosAtualizacaoPedido dados) {
        var pedido = pedidoRepository.getReferenceById(dados.id());
        pedido.atualizarInfoPedido(dados);
    }

    //DEL(Deletar Pedido(lógico))
    @DeleteMapping("/delete/{id}")
    @Transactional
    public void deletar(@PathVariable UUID id){
        var pedido = pedidoRepository.getReferenceById(id);
        pedido.excluirLogico();
    }



}