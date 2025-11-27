package com.algafood.algafood_api.domain.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.NegocioException;
import com.algafood.algafood_api.domain.exception.PedidoNaoEncontradoException;
import com.algafood.algafood_api.domain.model.Cidade;
import com.algafood.algafood_api.domain.model.FormaPagamento;
import com.algafood.algafood_api.domain.model.ItemPedido;
import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.model.Pedido;
import com.algafood.algafood_api.domain.model.StatusPedido;
import com.algafood.algafood_api.domain.repository.PedidoRepository;

@Service
public class EmissaoPedidoService {

    private static final String MSG_PEDIDO_NAO_ENCONTRADO = "Não existe um cadastro de pedido com código %s";

    @Autowired
    private PedidoRepository pedidoRepository;

    // Injeções dos Services necessários para buscar entidades por ID
    @Autowired
    private CadastroRestauranteService cadastroRestaurante;

    @Autowired
    private CadastroCidadeService cadastroCidade;

    @Autowired
    private CadastroUsuarioService cadastroUsuario;

    @Autowired
    private CadastroFormaPagamentoService cadastroFormaPagamento;

    @Autowired
    private CadastroProdutoService cadastroProduto;

    /**
     * Busca um pedido pelo código (String) e lança uma exceção se não for encontrado.
     * @param codigo O código único do pedido.
     * @return O objeto Pedido.
     */
    public Pedido buscarOuFalhar(String codigo) {
        return pedidoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new PedidoNaoEncontradoException(codigo));
    }

    /**
     * Implementa a lógica de emissão de um novo pedido.
     */
    @Transactional
    public Pedido emitir(Pedido pedido) {
        validarPedido(pedido);
        validarItens(pedido);
        calcularValoresPedido(pedido);

        // Atribui o Código UUID (Item 13.4 - Caso já tenha implementado)
        pedido.setCodigo(java.util.UUID.randomUUID().toString());

        // Define o status inicial
        pedido.setStatus(StatusPedido.CRIADO);

        return pedidoRepository.save(pedido);
    }
    
    // ⭐ MÉTODO 16.1: Confirmação de Pedido
    @Transactional
    public void confirmar(String codigoPedido) {
        // 1. Busca o pedido (lança 404 se não existir)
        Pedido pedido = buscarOuFalhar(codigoPedido);

        // 2. Valida a transição de status (usamos um método na entidade Pedido)
        pedido.confirmar(); 

        // 3. Persiste a alteração
        pedidoRepository.save(pedido); 
    }
    
    // ⭐ NOVO MÉTODO 16.2: Cancelamento de Pedido
    @Transactional
    public void cancelar(String codigoPedido) {
        // 1. Busca o pedido (lança 404 se não existir)
        Pedido pedido = buscarOuFalhar(codigoPedido);
        
        // 2. Valida a transição de status (método cancelar() na Entidade Pedido)
        pedido.cancelar(); 
        
        // 3. Persiste a alteração
        pedidoRepository.save(pedido);
    }

    // Conteúdo a adicionar no EmissaoPedidoService.java (após o método cancelar)

    // ⭐ NOVO MÉTODO 16.3: Entrega de Pedido
    @Transactional
    public void entregar(String codigoPedido) {
        // 1. Busca o pedido (lança 404 se não existir)
        Pedido pedido = buscarOuFalhar(codigoPedido);
        
        // 2. Valida a transição de status (método entregar() na Entidade Pedido)
        pedido.entregar(); 
        
        // 3. Persiste a alteração
        pedidoRepository.save(pedido);
    }

    // --- MÉTODOS DE VALIDAÇÃO E CÁLCULO ---

    private void validarPedido(Pedido pedido) {
        // Busca Entidades por ID para preencher o Pedido completo
        Cidade cidade = cadastroCidade.buscarOuFalhar(pedido.getEnderecoEntrega().getCidade().getId());
        Restaurante restaurante = cadastroRestaurante.buscarOuFalhar(pedido.getRestaurante().getId());
        FormaPagamento formaPagamento = cadastroFormaPagamento.buscarOuFalhar(pedido.getFormaPagamento().getId());
        Usuario cliente = cadastroUsuario.buscarOuFalhar(pedido.getCliente().getId());

        // Associa Entidades ao Pedido
        pedido.getEnderecoEntrega().setCidade(cidade);
        pedido.setRestaurante(restaurante);
        pedido.setCliente(cliente);
        pedido.setFormaPagamento(formaPagamento);
        pedido.setTaxaFrete(restaurante.getTaxaFrete());

        // Validação adicional: Verifica se a Forma de Pagamento é aceita pelo Restaurante
        if (!restaurante.aceitaFormaPagamento(formaPagamento)) {
            throw new NegocioException(String.format("Forma de pagamento '%s' não é aceita por este restaurante.",
                    formaPagamento.getDescricao()));
        }
    }

    private void validarItens(Pedido pedido) {
        // Itera sobre os itens do pedido e busca o produto (preenchendo preço e restaurante)
        pedido.getItens().forEach(item -> {
            Produto produto = cadastroProduto.buscarOuFalhar(
                    pedido.getRestaurante().getId(), item.getProduto().getId());

            item.setPedido(pedido);
            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());
        });
    }

    private void calcularValoresPedido(Pedido pedido) {
        // Itera sobre os itens para calcular o subtotal e o valor total
        pedido.getItens().forEach(ItemPedido::calcularPrecoTotal);

        BigDecimal subtotal = pedido.getItens().stream()
                .map(ItemPedido::getPrecoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pedido.setSubtotal(subtotal);
        pedido.setValorTotal(subtotal.add(pedido.getTaxaFrete()));
    }
}