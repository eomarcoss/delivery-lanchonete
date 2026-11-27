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
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

final class TelaPedidos extends JPanel {
    private final FluxoPedidos fluxo;
    private final JanelaPedido janela;
    private final List<Item> carrinho = new ArrayList<>();
    private final JTextField cliente = new JTextField();
    private final JTextField cidade = new JTextField();
    private final JTextField bairro = new JTextField();
    private final JTextField distancia = new JTextField("3");
    private final JComboBox<Modalidade> modalidade = new JComboBox<>(Modalidade.values());
    private final JComboBox<Produto> produto = new JComboBox<>(Produto.values());
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel itens = Estilo.modelo("Produto", "Qtd.", "Unitário", "Subtotal");
    private final JTable tabelaItens = Estilo.tabela(itens);
    private final DefaultTableModel etapas = Estilo.modelo("Canal", "Filtro", "Entrada", "Saída");
    private final JButton processar = Estilo.botao("Processar pedido", true);
    private final JLabel subtotal = Estilo.rotulo("—", Estilo.TEXTO, Font.BOLD, 16);
    private final JLabel frete = Estilo.rotulo("—", Estilo.TEXTO, Font.BOLD, 16);
    private final JLabel total = Estilo.rotulo("—", Estilo.AZUL, Font.BOLD, 20);
    private final JLabel status = Estilo.rotulo("Adicione um produto para começar.",
            Estilo.TEXTO_SECUNDARIO, Font.PLAIN, 13);

    TelaPedidos(FluxoPedidos fluxo, JanelaPedido janela) {
        super(new BorderLayout(0, 14));
        this.fluxo = fluxo;
        this.janela = janela;
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(19, 23, 19, 23));
        add(Estilo.cabecalho("Gerenciar pedidos", "Monte o carrinho e acompanhe o cálculo de entrega ou retirada."),
                BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout(0, 13));
        corpo.setOpaque(false);
        JPanel editor = new JPanel(new BorderLayout(0, 10));
        editor.setOpaque(false);
        JPanel colunas = new JPanel(new GridLayout(1, 2, 14, 0));
        colunas.setOpaque(false);
        colunas.add(criarDados());
        colunas.add(criarCarrinho());
        editor.add(colunas, BorderLayout.CENTER);
        editor.add(criarAcoes(), BorderLayout.SOUTH);
        corpo.add(editor, BorderLayout.NORTH);
        corpo.add(criarResultado(), BorderLayout.CENTER);
        JScrollPane rolagem = new JScrollPane(corpo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        add(rolagem, BorderLayout.CENTER);

        acompanharCampos();
    }

    JButton getBotaoProcessar() {
        return processar;
    }

    void selecionarProduto(Produto selecionado) {
        produto.setSelectedItem(selecionado);
    }

    private JPanel criarDados() {
        JPanel painel = Estilo.secao("Dados do pedido");
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 10));
        campos.setOpaque(false);
        campos.add(campo("Nome do cliente", cliente));

        JPanel local = new JPanel(new GridLayout(1, 2, 10, 0));
        local.setOpaque(false);
        local.add(campo("Cidade", cidade));
        local.add(campo("Bairro", bairro));
        campos.add(local);

        JPanel entrega = new JPanel(new GridLayout(1, 2, 10, 0));
        entrega.setOpaque(false);
        entrega.add(campo("Modalidade", modalidade));
        entrega.add(campo("Distância (km)", distancia));
        campos.add(entrega);
        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setOpaque(false);
        conteudo.add(campos, BorderLayout.NORTH);
        painel.add(conteudo, BorderLayout.CENTER);
        painel.add(criarResumo(), BorderLayout.SOUTH);
        return painel;
    }

    private static JPanel campo(String nome, JComponent componente) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.setOpaque(false);
        JLabel rotulo = Estilo.rotulo(nome, Estilo.TEXTO, Font.BOLD, 12);
        rotulo.setLabelFor(componente);
        componente.setPreferredSize(new Dimension(0, 29));
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(componente, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarCarrinho() {
        JPanel painel = Estilo.secao("Itens do pedido");
        JPanel selecao = new JPanel(new BorderLayout(0, 6));
        selecao.setOpaque(false);
        produto.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int linha,
                    boolean selecionado, boolean temFoco) {
                Object texto = valor;
                if (valor instanceof Produto) {
                    Produto item = (Produto) valor;
                    texto = item.getNome() + " · " + Moeda.formatar(item.getPreco());
                }
                return super.getListCellRendererComponent(lista, texto, linha, selecionado, temFoco);
            }
        });
        selecao.add(campo("Produto", produto), BorderLayout.NORTH);

        JPanel controles = new JPanel(new BorderLayout());
        controles.setOpaque(false);
        JPanel controleQuantidade = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        controleQuantidade.setOpaque(false);
        JLabel rotulo = Estilo.rotulo("Quantidade", Estilo.TEXTO, Font.BOLD, 12);
        rotulo.setLabelFor(quantidade);
        quantidade.setPreferredSize(new Dimension(55, 29));
        controleQuantidade.add(rotulo);
        controleQuantidade.add(quantidade);
        controles.add(controleQuantidade, BorderLayout.WEST);
        JButton adicionar = Estilo.botao("Adicionar item", true);
        adicionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                adicionarItem();
            }
        });
        controles.add(adicionar, BorderLayout.EAST);
        selecao.add(controles, BorderLayout.SOUTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 8));
        conteudo.setOpaque(false);
        conteudo.add(selecao, BorderLayout.NORTH);
        Estilo.larguras(tabelaItens, 175, 45, 68, 82);
        conteudo.add(Estilo.rolagem(tabelaItens, 108), BorderLayout.CENTER);

        JButton remover = Estilo.botao("Remover item", false);
        remover.setEnabled(false);
        remover.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                removerItem();
            }
        });
        tabelaItens.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent evento) {
                remover.setEnabled(tabelaItens.getSelectedRow() >= 0);
            }
        });
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(remover, BorderLayout.WEST);
        conteudo.add(rodape, BorderLayout.SOUTH);
        painel.add(conteudo, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAcoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painel.setOpaque(false);
        processar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                executarPedido(true);
            }
        });
        JButton cotar = Estilo.botao("Recalcular cotação", false);
        cotar.setToolTipText("Executa os filtros e mostra os valores calculados.");
        cotar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                executarPedido(false);
            }
        });
        JButton limpar = Estilo.botao("Limpar", false);
        limpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                limpar();
            }
        });
        painel.add(processar);
        painel.add(cotar);
        painel.add(limpar);
        return painel;
    }

    private JPanel criarResultado() {
        JPanel painel = Estilo.secao("Etapas do processamento");
        JTable tabela = Estilo.tabela(etapas);
        Estilo.larguras(tabela, 134, 170, 230, 310);
        painel.add(Estilo.rolagem(tabela, 138), BorderLayout.CENTER);

        painel.add(status, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarResumo() {
        JPanel resumo = new JPanel(new GridLayout(1, 3, 10, 0));
        resumo.setBackground(new Color(0xEFF5FD));
        resumo.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        resumo.add(valorDoResumo("Subtotal", subtotal));
        resumo.add(valorDoResumo("Frete", frete));
        resumo.add(valorDoResumo("Total", total));
        return resumo;
    }

    private static JPanel valorDoResumo(String titulo, JLabel valor) {
        JPanel painel = new JPanel(new GridLayout(0, 1, 0, 2));
        painel.setOpaque(false);
        painel.add(Estilo.rotulo(titulo, Estilo.TEXTO_SECUNDARIO, Font.PLAIN, 12));
        painel.add(valor);
        return painel;
    }

    private void acompanharCampos() {
        DocumentListener ouvinte = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                alterarPedido();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                alterarPedido();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                alterarPedido();
            }
        };
        cliente.getDocument().addDocumentListener(ouvinte);
        cidade.getDocument().addDocumentListener(ouvinte);
        bairro.getDocument().addDocumentListener(ouvinte);
        distancia.getDocument().addDocumentListener(ouvinte);
        modalidade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                boolean entrega = modalidade.getSelectedItem() == Modalidade.ENTREGA;
                distancia.setEnabled(entrega);
                cidade.setEnabled(entrega);
                bairro.setEnabled(entrega);
                alterarPedido();
            }
        });
    }

    private void adicionarItem() {
        try {
            quantidade.commitEdit();
        } catch (ParseException falha) {
            mostrarStatus("Informe uma quantidade entre 1 e 99.", Estilo.ERRO);
            quantidade.requestFocusInWindow();
            return;
        }
        Produto selecionado = (Produto) produto.getSelectedItem();
        int unidades = (Integer) quantidade.getValue();
        for (int linha = 0; linha < carrinho.size(); linha++) {
            Item item = carrinho.get(linha);
            if (item.getProduto() == selecionado) {
                int soma = item.getQuantidade() + unidades;
                if (soma > 99) {
                    mostrarStatus("O limite é de 99 unidades por produto.", Estilo.ERRO);
                    return;
                }
                carrinho.set(linha, new Item(selecionado, soma));
                atualizarCarrinho();
                return;
            }
        }
        carrinho.add(new Item(selecionado, unidades));
        atualizarCarrinho();
    }

    private void removerItem() {
        int linha = tabelaItens.getSelectedRow();
        if (linha >= 0) {
            carrinho.remove(linha);
            atualizarCarrinho();
        }
    }

    private void atualizarCarrinho() {
        itens.setRowCount(0);
        for (Item item : carrinho) {
            Produto produtoDoItem = item.getProduto();
            itens.addRow(new Object[] {produtoDoItem.getNome(), item.getQuantidade(),
                    Moeda.formatar(produtoDoItem.getPreco()), Moeda.formatar(item.calcularValor())});
        }
        alterarPedido();
    }

    private void executarPedido(boolean registrar) {
        limparResultado();
        Modalidade modo = (Modalidade) modalidade.getSelectedItem();
        BigDecimal quilometros = modo == Modalidade.ENTREGA ? lerDistancia() : null;
        Pedido pedido = new Pedido(carrinho, modo, quilometros);
        ResultadoPedido resultado = fluxo.processar(pedido);

        for (Etapa etapa : resultado.getEtapas()) {
            etapas.addRow(new Object[] {etapa.getCanal(), etapa.getFiltro(), etapa.getEntrada(), etapa.getSaida()});
        }
        if (!resultado.aprovado()) {
            mostrarStatus(resultado.getErro(), Estilo.ERRO);
            return;
        }

        subtotal.setText(Moeda.formatar(resultado.getSubtotal()));
        frete.setText(Moeda.formatar(resultado.getFrete()));
        total.setText(Moeda.formatar(resultado.getTotal()));
        if (registrar) {
            int numero = janela.registrarPedido(cliente.getText().strip(), cidade.getText().strip(),
                    bairro.getText().strip(), pedido, resultado);
            mostrarStatus("Pedido nº " + numero + " registrado no histórico.", Estilo.AZUL);
            processar.setEnabled(false);
        } else {
            mostrarStatus("Cotação atualizada.", Estilo.TEXTO_SECUNDARIO);
        }
    }

    private BigDecimal lerDistancia() {
        String valor = distancia.getText().strip().replace(',', '.');
        if (!valor.matches("[0-9]+(?:\\.[0-9]+)?")) {
            return null;
        }
        return new BigDecimal(valor);
    }

    private void limpar() {
        carrinho.clear();
        cliente.setText("");
        cidade.setText("");
        bairro.setText("");
        modalidade.setSelectedItem(Modalidade.ENTREGA);
        distancia.setText("3");
        produto.setSelectedIndex(0);
        quantidade.setValue(1);
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) quantidade.getEditor();
        editor.getTextField().setValue(1);
        atualizarCarrinho();
        cliente.requestFocusInWindow();
    }

    private void alterarPedido() {
        limparResultado();
        processar.setEnabled(true);
        if (carrinho.isEmpty()) {
            mostrarStatus("Adicione um produto para começar.", Estilo.TEXTO_SECUNDARIO);
        } else {
            mostrarStatus("Processe o pedido ou calcule uma cotação.", Estilo.TEXTO_SECUNDARIO);
        }
    }

    private void limparResultado() {
        etapas.setRowCount(0);
        subtotal.setText("—");
        frete.setText("—");
        total.setText("—");
    }

    private void mostrarStatus(String mensagem, Color cor) {
        status.setText(mensagem);
        status.setForeground(cor);
    }
}
