package br.edu.ufes.delivery.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

final class Estilo {
    static final Color FUNDO = new Color(0xF3F6F9);
    static final Color TEXTO = new Color(0x192A40);
    static final Color TEXTO_SECUNDARIO = new Color(0x49586D);
    static final Color LINHA = new Color(0xCFD7E0);
    static final Color AZUL = new Color(0x224F86);
    static final Color MENU = new Color(0xE7EEF7);
    static final Color SELECAO = new Color(0xECF4FD);
    static final Color ERRO = new Color(0xA33029);

    private Estilo() {
    }

    static JPanel pagina() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(16, 17, 15, 17));
        return painel;
    }

    static JPanel cabecalho(String titulo, String descricao) {
        JPanel painel = new JPanel(new BorderLayout(0, 5));
        painel.setOpaque(false);
        painel.add(rotulo(titulo, TEXTO, Font.BOLD, 22), BorderLayout.NORTH);
        painel.add(rotulo(descricao, TEXTO_SECUNDARIO, Font.PLAIN, 12), BorderLayout.CENTER);
        return painel;
    }

    static JPanel secao(String titulo) {
        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.setBackground(Color.WHITE);
        TitledBorder borda = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(LINHA), titulo);
        borda.setTitleColor(TEXTO);
        painel.setBorder(BorderFactory.createCompoundBorder(borda, BorderFactory.createEmptyBorder(4, 7, 6, 7)));
        return painel;
    }

    static JLabel rotulo(String texto, Color cor, int estilo, float tamanho) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setForeground(cor);
        rotulo.setFont(rotulo.getFont().deriveFont(estilo, tamanho));
        rotulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 3));
        return rotulo;
    }

    static JButton botao(String texto, boolean principal) {
        JButton botao = new JButton(texto);
        botao.setContentAreaFilled(false);
        botao.setOpaque(true);
        botao.setBackground(new Color(0xFAFBFC));
        botao.setForeground(TEXTO);
        botao.setFont(botao.getFont().deriveFont(principal ? Font.BOLD : Font.PLAIN, 12f));
        bordaBotao(botao, principal);
        return botao;
    }

    static void bordaBotao(JButton botao, boolean emDestaque) {
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(emDestaque ? new Color(0x6994C5) : LINHA),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    static JTable tabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(22);
        tabela.setGridColor(LINHA);
        tabela.setShowVerticalLines(true);
        tabela.setShowHorizontalLines(true);
        tabela.setForeground(TEXTO);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setSelectionBackground(SELECAO);
        tabela.setSelectionForeground(TEXTO);

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setBackground(new Color(0xF3F5F8));
        cabecalho.setForeground(TEXTO);
        cabecalho.setFont(cabecalho.getFont().deriveFont(Font.PLAIN));
        cabecalho.setPreferredSize(new Dimension(0, 23));
        cabecalho.setReorderingAllowed(false);
        if (cabecalho.getDefaultRenderer() instanceof DefaultTableCellRenderer) {
            DefaultTableCellRenderer renderizador = (DefaultTableCellRenderer) cabecalho.getDefaultRenderer();
            renderizador.setHorizontalAlignment(SwingConstants.LEFT);
        }
        return tabela;
    }

    static JScrollPane rolagem(JTable tabela, int altura) {
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(LINHA));
        rolagem.setPreferredSize(new Dimension(0, altura));
        return rolagem;
    }

    static void larguras(JTable tabela, int... larguras) {
        for (int coluna = 0; coluna < larguras.length; coluna++) {
            tabela.getColumnModel().getColumn(coluna).setPreferredWidth(larguras[coluna]);
        }
    }
}
