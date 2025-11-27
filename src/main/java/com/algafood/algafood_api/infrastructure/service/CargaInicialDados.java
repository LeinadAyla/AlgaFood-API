package com.algafood.algafood_api.infrastructure.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional; // Necessário para Optional.orElseGet()

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// IMPORTS DOS REPOSITÓRIOS -- ESTES ESTAVAM FALTANDO/INCOMPLETOS E FORAM CORRIGIDOS
import com.algafood.algafood_api.domain.repository.CozinhaRepository;
import com.algafood.algafood_api.domain.repository.RestauranteRepository;
import com.algafood.algafood_api.domain.repository.EstadoRepository;
import com.algafood.algafood_api.domain.repository.CidadeRepository;
import com.algafood.algafood_api.domain.repository.FormaPagamentoRepository;
import com.algafood.algafood_api.domain.repository.UsuarioRepository;
import com.algafood.algafood_api.domain.repository.PedidoRepository;

// IMPORTS DAS ENTIDADES DE DOMÍNIO
import com.algafood.algafood_api.domain.model.Cozinha;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.Estado;
import com.algafood.algafood_api.domain.model.Cidade;
import com.algafood.algafood_api.domain.model.FormaPagamento;
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.model.Endereco;
import com.algafood.algafood_api.domain.model.Pedido;
import com.algafood.algafood_api.domain.model.StatusPedido;


@Component
public class CargaInicialDados implements CommandLineRunner {

    // Injeção de todos os Repositórios Necessários
    @Autowired
    private CozinhaRepository cozinhaRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private EstadoRepository estadoRepository;

    @Autowired
    private CidadeRepository cidadeRepository;

    @Autowired
    private FormaPagamentoRepository formaPagamentoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        System.out.println("--- 🤖 Executando Carga Inicial de Dados de Teste (CommandLineRunner) ---");

        // ----------------------------------------------------
        // 1. CARGA DE COZINHAS (Usando find-or-create para segurança)
        // ----------------------------------------------------
        
        Cozinha tailandesa = getOrCreateCozinha("Tailandesa");
        Cozinha indiana = getOrCreateCozinha("Indiana");
        Cozinha brasileira = getOrCreateCozinha("Brasileira");
        
        // ----------------------------------------------------
        // 2. CARGA DE ESTADOS E CIDADES (Usando find-or-create para segurança)
        // ----------------------------------------------------

        // Busca ou cria o Estado
        Estado mg = getOrCreateEstado("Minas Gerais");
        Estado sp = getOrCreateEstado("São Paulo");

        // Busca ou cria as Cidades
        Cidade uberlandia = getOrCreateCidade("Uberlândia", mg);
        Cidade campinas = getOrCreateCidade("Campinas", sp);

        // ----------------------------------------------------
        // 3. CARGA DE FORMAS DE PAGAMENTO E USUÁRIOS (Usando find-or-create)
        // ----------------------------------------------------

        FormaPagamento cartaoCredito = getOrCreateFormaPagamento("Cartão de Crédito");

        Usuario maria = getOrCreateUsuario("Maria Joaquina (Runner)", "maria.joaquina.runner@algafood.com", "123");
        
        // ----------------------------------------------------
        // 4. CARGA DE RESTAURANTES
        // ----------------------------------------------------

        Restaurante r1 = new Restaurante();
        r1.setNome("Cantinho Mineiro (Novo)");
        r1.setTaxaFrete(new BigDecimal("9.90"));
        r1.setCozinha(brasileira);
        r1.setAtivo(true);
        r1.setAberto(true);

        // Configurando o Endereco do Restaurante
        Endereco enderecoRestaurante = new Endereco();
        enderecoRestaurante.setCidade(uberlandia);
        enderecoRestaurante.setCep("38400-901");
        enderecoRestaurante.setLogradouro("Rua Floriano Peixoto");
        enderecoRestaurante.setNumero("500");
        enderecoRestaurante.setBairro("Centro");
        r1.setEndereco(enderecoRestaurante);

        r1 = restauranteRepository.save(r1);

        // ----------------------------------------------------
        // 5. CARGA DE PEDIDOS
        // ----------------------------------------------------
        
        // Obtenha as entidades que acabamos de salvar/existentes:
        Restaurante restauranteTeste = r1;
        Usuario clienteTeste = maria;
        FormaPagamento formaPagamentoTeste = cartaoCredito;
        Cidade cidadeEntrega = uberlandia;

        // *** Endereço de Entrega para os Pedidos ***
        Endereco enderecoEntrega = new Endereco();
        enderecoEntrega.setCidade(cidadeEntrega);
        enderecoEntrega.setCep("38400-900");
        enderecoEntrega.setLogradouro("Rua das Flores");
        enderecoEntrega.setNumero("100");
        enderecoEntrega.setBairro("Jardim");
        
        // --- Pedido 1 (Hoje) ---
        Pedido pedido1 = new Pedido();
        pedido1.setCodigo("PED-2025-A");
        pedido1.setRestaurante(restauranteTeste);
        pedido1.setCliente(clienteTeste);
        pedido1.setFormaPagamento(formaPagamentoTeste);
        pedido1.setStatus(StatusPedido.CONFIRMADO);
        pedido1.setSubtotal(new BigDecimal("150.00"));
        pedido1.setTaxaFrete(new BigDecimal("9.90"));
        pedido1.setValorTotal(new BigDecimal("159.90"));
        pedido1.setDataCriacao(OffsetDateTime.now());
        pedido1.setDataConfirmacao(OffsetDateTime.now());
        pedido1.setEnderecoEntrega(enderecoEntrega);
        // NOTA: Se o seu Pedido exige ItensPedido, eles devem ser criados aqui!
        pedidoRepository.save(pedido1);

        // --- Pedido 2 (Hoje, 1 hora atrás) ---
        Pedido pedido2 = new Pedido();
        pedido2.setCodigo("PED-2025-B");
        pedido2.setRestaurante(restauranteTeste);
        pedido2.setCliente(clienteTeste);
        pedido2.setFormaPagamento(formaPagamentoTeste);
        pedido2.setStatus(StatusPedido.CONFIRMADO);
        pedido2.setSubtotal(new BigDecimal("80.00"));
        pedido2.setTaxaFrete(new BigDecimal("9.90"));
        pedido2.setValorTotal(new BigDecimal("89.90"));
        pedido2.setDataCriacao(OffsetDateTime.now().minusHours(1));
        pedido2.setDataConfirmacao(OffsetDateTime.now().minusHours(1));
        pedido2.setEnderecoEntrega(enderecoEntrega);
        // NOTA: Se o seu Pedido exige ItensPedido, eles devem ser criados aqui!
        pedidoRepository.save(pedido2);

        System.out.println("--- Pedidos de Teste Inseridos ---");
        System.out.println("--- Carga Inicial de Dados de Teste Concluída! 🥳 ---");
    }

    // --- Métodos Auxiliares find-or-create ---

    private Cozinha getOrCreateCozinha(String nome) {
        return cozinhaRepository.findByNome(nome)
                .orElseGet(() -> {
                    Cozinha c = new Cozinha();
                    c.setNome(nome);
                    return cozinhaRepository.save(c);
                });
    }

    private Estado getOrCreateEstado(String nome) {
        // Assume que existe um findByNome no EstadoRepository
        return estadoRepository.findByNome(nome)
                .orElseGet(() -> {
                    Estado e = new Estado();
                    e.setNome(nome);
                    return estadoRepository.save(e);
                });
    }
    
    private Cidade getOrCreateCidade(String nome, Estado estado) {
        // NOTA: Se a cidade já for inserida em um script SQL de teste, este método
        // precisará ser ajustado para usar um findByNomeAndEstado para evitar duplicidade.
        
        // Para o cenário de teste, criamos uma nova:
        Cidade c = new Cidade();
        c.setNome(nome);
        c.setEstado(estado);
        return cidadeRepository.save(c);
    }
    
    private FormaPagamento getOrCreateFormaPagamento(String descricao) {
        // Assume que existe um findByDescricao no FormaPagamentoRepository
        return formaPagamentoRepository.findByDescricao(descricao)
                .orElseGet(() -> {
                    FormaPagamento fp = new FormaPagamento();
                    fp.setDescricao(descricao);
                    return formaPagamentoRepository.save(fp);
                });
    }

    private Usuario getOrCreateUsuario(String nome, String email, String senha) {
        // Assume que existe um findByEmail no UsuarioRepository
        return usuarioRepository.findByEmail(email)
                .orElseGet(() -> {
                    Usuario u = new Usuario();
                    u.setNome(nome);
                    u.setEmail(email);
                    u.setSenha(senha);
                    return usuarioRepository.save(u);
                });
    }
}