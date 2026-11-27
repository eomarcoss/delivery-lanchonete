package br.edu.ufes.delivery.ui;

import br.edu.ufes.delivery.fluxo.FluxoPedidos;
import br.edu.ufes.delivery.pedido.Moeda;
import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.Pedido.Item;
import br.edu.ufes.delivery.pedido.Pedido.Modalidade;
import br.edu.ufes.delivery.pedido.Pedido.Produto;
import br.edu.ufes.delivery.pedido.ResultadoPedido;
import br.edu.ufes.delivery.pedido.ResultadoPedido.Etapa;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public final class JanelaPedido extends JFrame {
    private static final String VISAO_GERAL = "Visão geral";
    private static final String PRODUTOS = "Produtos";
    private static final String PEDIDOS = "Gerenciar pedidos";
    private static final String HISTORICO = "Histórico";

    private final CardLayout cartoes = new CardLayout();
    private final JPanel telas = new JPanel(cartoes);
    private final Map<String, JButton> menu = new LinkedHashMap<>();
    private final List<Registro> registros = new ArrayList<>();
    private final DefaultTableModel historico = Estilo.modelo("Pedido", "Cliente", "Modalidade", "Itens", "Total", "Status");
    private final JLabel totalPedidos = indicador();
    private final JLabel totalEntregas = indicador();
    private final JLabel totalRetiradas = indicador();
    private final JLabel valorDaSessao = indicador();
    private final TelaPedidos telaPedidos;
    private int entregas;
    private BigDecimal valorDosPedidos = BigDecimal.ZERO;

    public JanelaPedido(FluxoPedidos fluxo) {
        super("Lanchonete | Delivery");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                fluxo.close();
            }
        });

        telaPedidos = new TelaPedidos(fluxo, this);
        telas.add(criarVisaoGeral(), VISAO_GERAL);
        telas.add(criarProdutos(), PRODUTOS);
        telas.add(telaPedidos, PEDIDOS);
        telas.add(criarHistorico(), HISTORICO);

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.add(criarMenu(), BorderLayout.WEST);
        conteudo.add(telas, BorderLayout.CENTER);
        setContentPane(conteudo);
        atualizarIndicadores();
        mostrarTela(PEDIDOS);

        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(920, area.width), Math.min(650, area.height)));
        setSize(Math.min(1200, area.width), Math.min(770, area.height));
        setLocationRelativeTo(null);
    }

    private JPanel criarMenu() {
        JPanel lateral = new JPanel(new BorderLayout(0, 22));
        lateral.setBackground(Estilo.MENU);
        lateral.setPreferredSize(new Dimension(185, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(21, 14, 18, 14));

        JPanel marca = new JPanel(new GridLayout(0, 1, 0, 1));
        marca.setOpaque(false);
        marca.add(Estilo.rotulo("Delivery", Color.WHITE, Font.BOLD, 25));
        marca.add(Estilo.rotulo("Lanchonete", new Color(0xC4D6EF), Font.PLAIN, 14));
        lateral.add(marca, BorderLayout.NORTH);

        JPanel links = new JPanel(new GridLayout(0, 1, 0, 6));
        links.setOpaque(false);
        links.add(criarLink(VISAO_GERAL));
        links.add(criarLink(PRODUTOS));
        links.add(criarLink(PEDIDOS));
        links.add(criarLink(HISTORICO));

        JPanel navegacao = new JPanel(new BorderLayout());
        navegacao.setOpaque(false);
        navegacao.add(links, BorderLayout.NORTH);
        lateral.add(navegacao, BorderLayout.CENTER);
        return lateral;
    }

    private JButton criarLink(String titulo) {
        JButton botao = new JButton(titulo);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setContentAreaFilled(false);
        botao.setOpaque(true);
        botao.setForeground(Color.WHITE);
        botao.setFont(botao.getFont().deriveFont(Font.BOLD, 13f));
        botao.setBorder(BorderFactory.createEmptyBorder(11, 11, 11, 11));
        botao.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                mostrarTela(titulo);
            }
        });
        menu.put(titulo, botao);
        return botao;
    }

    private void mostrarTela(String nome) {
        cartoes.show(telas, nome);
        for (Map.Entry<String, JButton> item : menu.entrySet()) {
            item.getValue().setBackground(item.getKey().equals(nome) ? Estilo.AZUL : Estilo.MENU);
        }
        if (nome.equals(PEDIDOS)) {
            getRootPane().setDefaultButton(telaPedidos.getBotaoProcessar());
        } else {
            getRootPane().setDefaultButton(null);
        }
    }

    private JPanel criarVisaoGeral() {
        JPanel pagina = Estilo.pagina();
        JPanel topo = new JPanel(new BorderLayout(0, 16));
        topo.setOpaque(false);
        topo.add(Estilo.cabecalho(VISAO_GERAL, "Acompanhe os pedidos confirmados nesta sessão."), BorderLayout.NORTH);

        JPanel resumo = new JPanel(new GridLayout(1, 4, 12, 0));
        resumo.setOpaque(false);
        resumo.add(cartaoIndicador("Pedidos registrados", totalPedidos));
        resumo.add(cartaoIndicador("Entregas", totalEntregas));
        resumo.add(cartaoIndicador("Retiradas", totalRetiradas));
        resumo.add(cartaoIndicador("Total da sessão", valorDaSessao));
        topo.add(resumo, BorderLayout.CENTER);
        pagina.add(topo, BorderLayout.NORTH);

        JPanel lista = Estilo.secao("Pedidos da sessão");
        lista.add(Estilo.rolagem(criarTabelaHistorico(), 210), BorderLayout.CENTER);
        JButton novoPedido = Estilo.botao("Abrir pedidos", true);
        novoPedido.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                mostrarTela(PEDIDOS);
            }
        });
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.add(novoPedido, BorderLayout.WEST);
        lista.add(acoes, BorderLayout.SOUTH);
        pagina.add(lista, BorderLayout.CENTER);
        return pagina;
    }

    private static JPanel cartaoIndicador(String titulo, JLabel valor) {
        JPanel painel = Estilo.secao(titulo);
        painel.add(valor, BorderLayout.CENTER);
        return painel;
    }

    private static JLabel indicador() {
        return Estilo.rotulo("", Estilo.AZUL, Font.BOLD, 25);
    }

    private void atualizarIndicadores() {
        totalPedidos.setText(Integer.toString(registros.size()));
        totalEntregas.setText(Integer.toString(entregas));
        totalRetiradas.setText(Integer.toString(registros.size() - entregas));
        valorDaSessao.setText(Moeda.formatar(valorDosPedidos));
    }

    private JPanel criarProdutos() {
        JPanel pagina = Estilo.pagina();
        pagina.add(Estilo.cabecalho(PRODUTOS, "Consulte o cardápio e escolha um produto para o pedido."), BorderLayout.NORTH);
        DefaultTableModel modelo = Estilo.modelo("Código", "Produto", "Descrição", "Preço");
        Produto[] produtos = Produto.values();
        for (Produto produto : produtos) {
            modelo.addRow(new Object[] {produto.getCodigo(), produto.getNome(), produto.getDescricao(),
                    Moeda.formatar(produto.getPreco())});
        }
        JTable tabela = Estilo.tabela(modelo);
        Estilo.larguras(tabela, 76, 250, 385, 103);
        JButton escolher = Estilo.botao("Selecionar no pedido", true);
        escolher.setEnabled(false);
        tabela.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent evento) {
                escolher.setEnabled(tabela.getSelectedRow() >= 0);
            }
        });
        escolher.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                int linha = tabela.getSelectedRow();
                if (linha >= 0) {
                    telaPedidos.selecionarProduto(produtos[linha]);
                    mostrarTela(PEDIDOS);
                }
            }
        });

        JPanel lista = Estilo.secao("Cardápio disponível");
        lista.add(Estilo.rolagem(tabela, 220), BorderLayout.CENTER);
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.add(escolher, BorderLayout.WEST);
        lista.add(acoes, BorderLayout.SOUTH);
        pagina.add(lista, BorderLayout.CENTER);
        return pagina;
    }

    private JPanel criarHistorico() {
        JPanel pagina = Estilo.pagina();
        pagina.add(Estilo.cabecalho("Histórico de pedidos", "Selecione um pedido para rever as etapas do Camel."),
                BorderLayout.NORTH);

        JPanel corpo = new JPanel(new GridLayout(2, 1, 0, 14));
        corpo.setOpaque(false);
        JPanel lista = Estilo.secao("Pedidos da sessão");
        JTable tabela = criarTabelaHistorico();
        lista.add(Estilo.rolagem(tabela, 175), BorderLayout.CENTER);
        corpo.add(lista);

        JPanel detalhes = Estilo.secao("Etapas do pedido selecionado");
        DefaultTableModel etapas = Estilo.modelo("Canal", "Filtro", "Entrada", "Saída");
        JTable trilha = Estilo.tabela(etapas);
        Estilo.larguras(trilha, 128, 170, 230, 300);
        JLabel destino = Estilo.rotulo("Selecione um pedido na tabela.", Estilo.TEXTO_SECUNDARIO, Font.PLAIN, 13);
        detalhes.add(Estilo.rolagem(trilha, 128), BorderLayout.CENTER);
        detalhes.add(destino, BorderLayout.SOUTH);
        corpo.add(detalhes);
        pagina.add(corpo, BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent evento) {
                if (!evento.getValueIsAdjusting()) {
                    atualizarDetalhes(tabela.getSelectedRow(), etapas, destino);
                }
            }
        });
        return pagina;
    }

    private JTable criarTabelaHistorico() {
        JTable tabela = Estilo.tabela(historico);
        Estilo.larguras(tabela, 60, 155, 100, 320, 105, 100);
        return tabela;
    }

    private void atualizarDetalhes(int linha, DefaultTableModel etapas, JLabel destino) {
        etapas.setRowCount(0);
        if (linha < 0) {
            destino.setText("Selecione um pedido na tabela.");
            return;
        }
        Registro registro = registros.get(linha);
        for (Etapa etapa : registro.resultado.getEtapas()) {
            etapas.addRow(new Object[] {etapa.getCanal(), etapa.getFiltro(), etapa.getEntrada(), etapa.getSaida()});
        }
        destino.setText(registro.destino);
    }

    int registrarPedido(String cliente, String cidade, String bairro, Pedido pedido, ResultadoPedido resultado) {
        int numero = registros.size() + 1;
        registros.add(new Registro(descreverDestino(cidade, bairro, pedido), resultado));
        String nome = cliente.isEmpty() ? "Cliente avulso" : cliente;
        StringBuilder itens = new StringBuilder();
        for (Item item : pedido.getItens()) {
            if (itens.length() > 0) {
                itens.append(", ");
            }
            itens.append(item.getQuantidade()).append("x ").append(item.getProduto().getNome());
        }
        historico.addRow(new Object[] {numero, nome, pedido.getModalidade(), itens.toString(),
                Moeda.formatar(resultado.getTotal()), "Aprovado"});
        if (pedido.getModalidade() == Modalidade.ENTREGA) {
            entregas++;
        }
        valorDosPedidos = valorDosPedidos.add(resultado.getTotal());
        atualizarIndicadores();
        return numero;
    }

    private static String descreverDestino(String cidade, String bairro, Pedido pedido) {
        if (pedido.getModalidade() == Modalidade.RETIRADA) {
            return "Retirada no balcão";
        }
        String destino = "Entrega · " + pedido.getDistanciaKm().toPlainString().replace('.', ',') + " km";
        if (!bairro.isEmpty()) {
            destino += " · " + bairro;
        }
        if (!cidade.isEmpty()) {
            destino += " · " + cidade;
        }
        return destino;
    }

    private static final class Registro {
        private final String destino;
        private final ResultadoPedido resultado;

        private Registro(String destino, ResultadoPedido resultado) {
            this.destino = destino;
            this.resultado = resultado;
        }
    }
}
