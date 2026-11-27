package br.edu.ufes.delivery.ui;

import br.edu.ufes.delivery.fluxo.FluxoPedidos;
import br.edu.ufes.delivery.pedido.Moeda;
import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.Pedido.Item;
import br.edu.ufes.delivery.pedido.Pedido.Modalidade;
import br.edu.ufes.delivery.pedido.Pedido.Produto;
import br.edu.ufes.delivery.pedido.ResultadoPedido;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

public final class JanelaPedido extends JFrame {
    private static final Color FUNDO = new Color(0xF6F5F0);
    private static final Color TEXTO = new Color(0x23342B);
    private static final Color VERDE = new Color(0x276747);
    private static final Color ERRO = new Color(0xA33029);

    private final FluxoPedidos fluxo;
    private final Map<Produto, JSpinner> quantidades = new EnumMap<>(Produto.class);
    private final JComboBox<Modalidade> modalidade = new JComboBox<>(Modalidade.values());
    private final JTextField distancia = new JTextField("3", 6);
    private final JLabel subtotal = new JLabel("—", SwingConstants.RIGHT);
    private final JLabel frete = new JLabel("—", SwingConstants.RIGHT);
    private final JLabel total = new JLabel("—", SwingConstants.RIGHT);
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel etapas = new DefaultTableModel(
            new String[] {"Canal", "Filtro", "Entrada", "Saída"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public JanelaPedido(FluxoPedidos fluxo) {
        super("Lanchonete — Pedidos");
        this.fluxo = fluxo;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                fluxo.close();
            }
        });

        JPanel conteudo = new JPanel(new BorderLayout(0, 14));
        conteudo.setBackground(FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        setContentPane(conteudo);

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        JLabel titulo = new JLabel("Pedido da lanchonete");
        titulo.setForeground(TEXTO);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 25f));
        topo.add(titulo, BorderLayout.NORTH);

        JPanel blocos = new JPanel(new GridLayout(1, 2, 14, 0));
        blocos.setOpaque(false);
        blocos.add(criarCardapio());
        blocos.add(criarResumo());
        topo.add(blocos, BorderLayout.CENTER);
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(criarTabela(), BorderLayout.CENTER);

        setMinimumSize(new Dimension(840, 510));
        setSize(970, 555);
        setLocationRelativeTo(null);
    }

    private JPanel criarCardapio() {
        JPanel painel = secao("Cardápio");
        JPanel grade = new JPanel(new GridLayout(0, 3, 8, 5));
        grade.setOpaque(false);
        grade.add(new JLabel("Produto"));
        grade.add(new JLabel("Preço unitário"));
        grade.add(new JLabel("Quantidade"));

        for (Produto produto : Produto.values()) {
            JSpinner quantidade = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
            quantidades.put(produto, quantidade);
            JLabel nome = new JLabel(produto.getNome());
            nome.setLabelFor(quantidade);
            grade.add(nome);
            grade.add(new JLabel(Moeda.formatar(produto.getPreco())));
            grade.add(quantidade);
        }
        painel.add(grade, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarResumo() {
        JPanel painel = secao("Resumo do pedido");
        JPanel valores = new JPanel(new GridLayout(0, 2, 8, 3));
        valores.setOpaque(false);
        valores.add(new JLabel("Modalidade"));
        valores.add(modalidade);
        JLabel rotuloDistancia = new JLabel("Distância (km)");
        rotuloDistancia.setLabelFor(distancia);
        valores.add(rotuloDistancia);
        valores.add(distancia);
        valores.add(new JLabel("Subtotal"));
        valores.add(subtotal);
        valores.add(new JLabel("Frete"));
        valores.add(frete);
        JLabel rotuloTotal = new JLabel("Total");
        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD));
        total.setFont(total.getFont().deriveFont(Font.BOLD, 16f));
        total.setForeground(VERDE);
        valores.add(rotuloTotal);
        valores.add(total);
        painel.add(valores, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        acoes.setOpaque(false);
        JButton limpar = new JButton("Limpar");
        limpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                limpar();
            }
        });
        JButton processar = new JButton("Processar pedido");
        processar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                processar();
            }
        });
        acoes.add(limpar);
        acoes.add(processar);
        painel.add(acoes, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(processar);
        modalidade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                distancia.setEnabled(modalidade.getSelectedItem() == Modalidade.ENTREGA);
            }
        });
        return painel;
    }

    private JPanel criarTabela() {
        JPanel painel = secao("Etapas do processamento");
        JTable tabela = new JTable(etapas);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(210);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(370);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        painel.add(status, BorderLayout.SOUTH);
        return painel;
    }

    private static JPanel secao(String titulo) {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDADFD8)),
                BorderFactory.createEmptyBorder(11, 12, 11, 12)));
        JLabel rotulo = new JLabel(titulo);
        rotulo.setForeground(TEXTO);
        rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD, 15f));
        painel.add(rotulo, BorderLayout.NORTH);
        return painel;
    }

    private void processar() {
        limparResultado();
        List<Item> itens = new ArrayList<>();
        for (Map.Entry<Produto, JSpinner> linha : quantidades.entrySet()) {
            JSpinner spinner = linha.getValue();
            try {
                spinner.commitEdit();
            } catch (ParseException falha) {
                mostrarStatus("Confira a quantidade de " + linha.getKey().getNome() + ".", ERRO);
                spinner.requestFocusInWindow();
                return;
            }
            int quantidade = (Integer) spinner.getValue();
            if (quantidade > 0) {
                itens.add(new Item(linha.getKey(), quantidade));
            }
        }

        Modalidade modo = (Modalidade) modalidade.getSelectedItem();
        BigDecimal quilometros = modo == Modalidade.ENTREGA ? lerDistancia() : null;
        ResultadoPedido resultado = fluxo.processar(new Pedido(itens, modo, quilometros));
        for (ResultadoPedido.Etapa etapa : resultado.getEtapas()) {
            etapas.addRow(new Object[] {etapa.getCanal(), etapa.getFiltro(), etapa.getEntrada(), etapa.getSaida()});
        }
        if (resultado.aprovado()) {
            subtotal.setText(Moeda.formatar(resultado.getSubtotal()));
            frete.setText(Moeda.formatar(resultado.getFrete()));
            total.setText(Moeda.formatar(resultado.getTotal()));
            mostrarStatus("Pedido processado.", VERDE);
        } else {
            mostrarStatus(resultado.getErro(), ERRO);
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
        for (JSpinner spinner : quantidades.values()) {
            spinner.setValue(0);
            JComponent componente = spinner.getEditor();
            if (componente instanceof JSpinner.DefaultEditor) {
                JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) componente;
                editor.getTextField().setValue(0);
            }
        }
        modalidade.setSelectedItem(Modalidade.ENTREGA);
        distancia.setText("3");
        limparResultado();
    }

    private void limparResultado() {
        etapas.setRowCount(0);
        subtotal.setText("—");
        frete.setText("—");
        total.setText("—");
        mostrarStatus(" ", TEXTO);
    }

    private void mostrarStatus(String mensagem, Color cor) {
        status.setText(mensagem);
        status.setForeground(cor);
    }
}
