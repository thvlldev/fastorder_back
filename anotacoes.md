#05/11/2026

1.0 -- Tela home:

**GET de produtos ativos -> feito ,testado
**GET de produtos ativos por categoria -> ##FEITO E TESTADO
**GET de produto por nome, pra barra de busca -> adicionado, feito, testado
**GET de nome do usuario atual -> tirei, é o mesmo GET de usuario por id

1.1 -- Tela produto, ligada a home:

**GET de produto por id -> feito, testado

Ingredientes removíveis vão dentro da observação do item, sem tabela nova. Nota, avaliações e tempo estimado ficam fora do projeto.

2.0 -- Tela carrinho, finalizar pedido:

O carrinho fica só no front até confirmar, então os GETs de pedido saíram daqui.

**GET de endereco ativo por id do usuario -> feito, testado
**POST de criar pedido com itens -> adicionado, feito em /pedido/criar-pedido-com-itens, testado
O app manda usuarioId, enderecoId, forma de pagamento e a lista de itens com produtoId, quantidade e observacao. O back define numero, data, status e total, com o preço vindo do banco. O Pedido ganha endereco, pagamento e taxa de entrega.

2.1 -- Login e cadastro:

**POST de cadastro de cliente com hash -> adicionado, feito, testado, em /cliente/criar-cliente
**POST de login -> adicionado, Feito Funcionando no Insomnia
**PUT de alterar senha -> adicionado, feito e testado

2.2 -- Pedidos: confirmação, meus pedidos e acompanhar. Vieram do 2.0:

**GET de pedido por id, com os itens dentro -> feito em /pedido/buscar-pedido/{id}, testado
**GET de pedidos do usuario, não excluídos, mais recentes primeiro, com os itens dentro -> feito em /pedido/listar-pedidos-usuario/{usuarioId}, testado
**GET de itens_pedido por id do pedido -> tirei, os itens vêm dentro do pedido

3.0 -- Tela perfil:

**GET de usuario por id sem hash_senha -> feito, testado
**GET de cliente por id com telefone e pagamento -> adicionado, feito, testado

Telefone e pagamento já existiam no Cliente, e o PUT deles também, em /cliente/atualizar-cliente.

Falta fazer, em ordem:

    GET de produtos ativos por categoria
    POST de login
    PUT de alterar senha
    GET de pedido por id e GET de pedidos do usuario, com os itens dentro -> feito, testado
    POST de criar pedido com itens -> feito, testado

Pendências soltas:

Decidir a chave do ItemPedido, a composta não deixa o mesmo produto duas vezes no pedido com observações diferentes.
listar-clientes e o GET de endereços ainda devolvem o hash_senha, trocar por DTO.
O criar-usuario antigo grava a senha em texto puro.
E-mail único no banco.
Decidir o valor da taxa de entrega, hoje é 5.00 fixo no PedidoService.
Decidir se o /pedido/criar-pedido antigo sai, ele ainda aceita numero, total e status vindos do app.

#15/11/2026

Feito nesse dia: POST de criar pedido com itens, GET de pedido por id e GET de pedidos do usuario. Os três foram testados com a API rodando local contra o banco, incluindo os erros 400 e 404.

O alter_pedido.sql já foi rodado no banco em 15/11/2026, a tabela pedido tem as três colunas novas. Não rodar de novo. O pedido antigo ficou com endereco e pagamento NULL e taxa 0.

Alterações em código que já existia:

Pedido.java -> ganhou endereco (endereco_cliente_id), metodoPagamento (pedido_metodo_pagamento) e taxaEntrega (pedido_taxa_entrega), mais um construtor novo pro pedido com itens. O construtor antigo não mudou.
PedidoController.java -> ganhou o PedidoService e os três endpoints novos. Os antigos não mudaram.
PedidoRepository.java -> ganhou findByUsuarioIdAndAtivoTrueOrderByDataDesc.
ItemPedidoRepository.java -> ganhou findByPedidoId.

Arquivos novos:

service/PedidoService.java -> regra do pedido com itens, no mesmo formato do AuthService.
model/pedido/DadosCadastroPedidoComItens.java e DadosItemPedido.java -> o que o app manda.
model/pedido/DadosListagemPedido.java e DadosEnderecoPedido.java -> pedido com os itens dentro, sem o usuario, pra não devolver hash_senha.
model/ItemPedido/DadosListagemItemPedido.java -> item com nome e imagem do produto.
alter_pedido.sql -> as três colunas novas do pedido.

Como ficou o POST /pedido/criar-pedido-com-itens:

O /pedido/criar-pedido antigo ficou como estava, por isso a rota nova tem outro nome.
Corpo: { "usuarioId": 1, "enderecoId": 1, "metodoPagamento": "PIX", "itens": [ { "produtoId": 1, "quantidade": 2, "observacao": "sem cebola" } ] }
A forma de pagamento usa o mesmo enum MetodoPagamento do Cliente, e o campo se chama metodoPagamento.
Numero sai como FO + data e hora + 4 caracteres, status começa PENDENTE, total é a soma dos itens com o preço do banco mais a taxa de entrega.
Devolve o pedido criado com os itens dentro, igual aos GETs.
Devolve 404 se usuario, endereco ou produto não existir, ou se o endereco estiver inativo ou for de outro usuario.
Devolve 400 se não vier forma de pagamento, se a lista de itens vier vazia, se a quantidade for zero ou negativa, se o produto estiver inativo ou INDISPONIVEL, ou se o mesmo produto vier duas vezes. Esse último é por causa da chave composta do ItemPedido, que continua pendente.

Dados de teste que ficaram no banco, os dois com exclusão lógica:

endereco_cliente 1 (Rua TESTE, usuario 1) -> criado pra testar, porque não existia nenhum endereço. Está inativo.
pedido FO20261115164407-095E (usuario 1, 2 itens, total 106.70) -> está com pedido_ativo 0, não aparece no listar-pedidos-usuario.

O arredondamento do total pra 2 casas no PedidoService entrou depois do teste, só foi compilado.

#15/11/2026 -- Front end ligado no back

Alteração no back:

CorsConfig.java (novo) -> libera o navegador a chamar a API a partir do Expo web (localhost em outra porta). Sem isso o front web não consegue falar com o back. Nenhum endpoint mudou.

O que cada tela do front usa:

Início -> listar-produtos-ativos, listar-produtos-ativos-por-categoria e buscar-produto-por-nome.
Produto -> buscar-produto/{id}. A observação do item vai no carrinho.
Carrinho -> só no front. Sem login, o botão de pagamento leva pro login.
Finalizar pedido -> buscar-cliente (pagamento preferido), listar-enderecos-usuario, criar-endereco ou atualizar-endereco, e criar-pedido-com-itens.
Pedido confirmado / acompanhar -> buscar-pedido/{id}.
Pedidos -> listar-pedidos-usuario/{usuarioId}.
Perfil -> buscar-cliente, atualizar-cliente (telefone e pagamento), alterar-senha, endereço.
Login -> auth/login. Cadastro -> cliente/criar-cliente e depois login automático.

Estrutura nova no front (src/App):

services/api.js -> todas as chamadas do back e o BASE_URL. No celular trocar localhost pelo IP do computador.
contexts/AuthContext.jsx -> usuário logado. No navegador fica salvo no localStorage, no celular vale até fechar o app.
contexts/CarrinhoContext.jsx -> carrinho em memória.
utils/formatos.js -> categorias, pagamentos e status iguais aos enums do back, e formatação de preço e data.
components -> ProdutoImagem, Cabecalho, EstadoVazio e EnderecoCard.
screens -> FinalizarPedidoScreen e PedidoConfirmadoScreen são novas. As outras foram terminadas.
routes -> a Stack virou a navegação principal e as abas são a primeira tela dela.

Alterações em código do front que já existia:

Button.jsx -> não recebia onPress, por isso nenhum botão funcionava. Ganhou onPress e disabled.
LabeledInput.jsx -> ganhou value, onChangeText, secureTextEntry, keyboardType e autoCapitalize. Corrigido heigth -> height na sombra.
Login e Cadastro -> ImageBackground vinha de react-native-web, troquei pra react-native. Pressable com texto solto virou Pressable com Text dentro. O "Esqueci minha senha" saiu porque não existe endpoint pra isso.
BottomRoutes -> initialRouteName voltou pra inicio, ganhou ícones e o contador do carrinho.
Perfil -> ícones menores e dados vindos do back. O layout dos cartões foi mantido.

Diferenças do wireframe, onde valeu o que já existe no projeto:

Categorias são as do back (Ofertas, Carne, Frango, Acompanhamentos, Sobremesas, Bebidas), não Lanches/Pizzas.
Pagamento é PIX, Cartão e Dinheiro, como no enum do back.
Taxa de entrega 5,00 (TAXA_ENTREGA no api.js, igual ao PedidoService), não 5,99.
Sem nota, avaliações, tempo estimado e selos MAIS PEDIDO/NOVO. Sem a lista de retirar ingredientes, vai na observação.
Destaques mostra os produtos da categoria OFERTAS. Hoje não tem nenhum, então a seção não aparece.
Endereço só tem rua, número e complemento. Sem bairro e CEP.
Cadastro manteve o campo telefone que já estava na tela.
Produto, finalizar e pedido confirmado abrem sem a barra de abas.
Login e cadastro mantiveram o fundo com a imagem que já estava no projeto.
Número do pedido é o do back (FO + data), não um número curto.
Fontes do wireframe não foram instaladas, usa a fonte do sistema.

Testado no navegador (Expo web) com o back local: cardápio, produto, carrinho, cadastro, login certo e errado, criar endereço, confirmar pedido, acompanhar, lista de pedidos, trocar pagamento preferido, sair.
Não testado: editar telefone e alterar senha pela tela, filtro de categoria e busca pela tela, e o app no celular (Expo Go).

Conta de teste criada pelo cadastro do app:

email teste.front@fastorder.test, senha FrontTeste#2026. Tem um endereço (Rua de Teste, 10) e um pedido PENDENTE.

Pendências do front:



