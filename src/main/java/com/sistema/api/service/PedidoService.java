package com.sistema.api.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sistema.api.model.ItemPedido.DadosListagemItemPedido;
import com.sistema.api.model.ItemPedido.ItemPedido;
import com.sistema.api.model.ItemPedido.ItemPedidoRepository;
import com.sistema.api.model.endereco.EnderecoRepository;
import com.sistema.api.model.pedido.*;
import com.sistema.api.model.produto.Produto;
import com.sistema.api.model.produto.ProdutoRepository;
import com.sistema.api.model.usuario.UsuarioRepository;

@Service
public class PedidoService {

    //Taxa fixa por enquanto, o valor ainda não foi decidido (ver anotacoes.md)
    private static final double TAXA_ENTREGA = 5.00;

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnderecoRepository enderecoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ItemPedidoRepository itemPedidoRepository,
                         ProdutoRepository produtoRepository, UsuarioRepository usuarioRepository,
                         EnderecoRepository enderecoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
        this.enderecoRepository = enderecoRepository;
    }

    @Transactional
    public DadosListagemPedido criarPedidoComItens(DadosCadastroPedidoComItens dados) {
        // 1. usuário precisa existir e estar ativo
        var usuario = usuarioRepository.findById(dados.usuarioId())
            .orElseThrow(() -> naoEncontrado("Usuário não encontrado"));
        if (!usuario.isAtivo()) {
            throw naoEncontrado("Usuário não encontrado");
        }

        // 2. endereço precisa estar ativo e ser do próprio usuário
        var endereco = enderecoRepository.findById(dados.enderecoId())
            .orElseThrow(() -> naoEncontrado("Endereço não encontrado"));
        if (!endereco.isAtivo() || endereco.getUsuario().getId() != usuario.getId()) {
            throw naoEncontrado("Endereço não encontrado");
        }

        if (dados.metodoPagamento() == null) {
            throw requisicaoInvalida("Forma de pagamento é obrigatória");
        }
        if (dados.itens() == null || dados.itens().isEmpty()) {
            throw requisicaoInvalida("O pedido precisa ter pelo menos um item");
        }

        // 3. valida os itens e soma o total com o preço que está no banco
        var produtos = new ArrayList<Produto>();
        var produtosNoPedido = new HashSet<Integer>();
        double subtotal = 0;
        for (var item : dados.itens()) {
            if (item.quantidade() <= 0) {
                throw requisicaoInvalida("Quantidade do item deve ser maior que zero");
            }
            // a chave composta do ItemPedido não deixa o mesmo produto duas vezes no pedido
            if (!produtosNoPedido.add(item.produtoId())) {
                throw requisicaoInvalida("Produto " + item.produtoId() + " repetido no pedido");
            }
            var produto = produtoRepository.findById(item.produtoId())
                .orElseThrow(() -> naoEncontrado("Produto " + item.produtoId() + " não encontrado"));
            if (!produto.isAtivo() || produto.getStatus() != com.sistema.api.model.produto.Status.DISPONIVEL) {
                throw requisicaoInvalida("Produto " + produto.getNome() + " indisponível");
            }
            produtos.add(produto);
            subtotal += produto.getPreco() * item.quantidade();
        }

        // 4. salva o pedido
        var total = Math.round((subtotal + TAXA_ENTREGA) * 100) / 100.0;//arredonda pra 2 casas, double dá 106.69999
        var pedido = pedidoRepository.save(new Pedido(dados, usuario, endereco, gerarNumero(), TAXA_ENTREGA, total));

        // 5. salva os itens com o preço do banco
        var itens = new ArrayList<DadosListagemItemPedido>();
        for (int i = 0; i < dados.itens().size(); i++) {
            var item = dados.itens().get(i);
            var produto = produtos.get(i);
            var itemPedido = itemPedidoRepository.save(
                new ItemPedido(produto, pedido, item.quantidade(), produto.getPreco(), item.observacao()));
            itens.add(new DadosListagemItemPedido(itemPedido));
        }

        return new DadosListagemPedido(pedido, itens);
    }

    public DadosListagemPedido buscarPorId(UUID id) {
        var pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> naoEncontrado("Pedido não encontrado"));
        return comItens(pedido);
    }

    public List<DadosListagemPedido> listarPorUsuario(int usuarioId) {
        return pedidoRepository.findByUsuarioIdAndAtivoTrueOrderByDataDesc(usuarioId)
            .stream().map(this::comItens).toList();
    }

    private DadosListagemPedido comItens(Pedido pedido) {
        var itens = itemPedidoRepository.findByPedidoId(pedido.getId())
            .stream().map(DadosListagemItemPedido::new).toList();
        return new DadosListagemPedido(pedido, itens);
    }

    // pedido_numero é unique e tem até 30 caracteres
    private String gerarNumero() {
        var data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        var sufixo = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "FO" + data + "-" + sufixo;
    }

    private ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }

    private ResponseStatusException requisicaoInvalida(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }
}
