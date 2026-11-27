package br.edu.ufes.delivery.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

final class Estilo {
    static final Color FUNDO = new Color(0xEFF3F8);
    static final Color TEXTO = new Color(0x182B45);
    static final Color TEXTO_SECUNDARIO = new Color(0x51647F);
    static final Color LINHA = new Color(0xD8E1ED);
    static final Color AZUL = new Color(0x1854A6);
    static final Color MENU = new Color(0x172D4D);
    static final Color ERRO = new Color(0xA33029);

    private Estilo() {
    }

    static JPanel pagina() {
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(19, 23, 19, 23));
        return painel;
    }

    static JPanel cabecalho(String titulo, String descricao) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.setOpaque(false);
        painel.add(rotulo(titulo, TEXTO, Font.BOLD, 27), BorderLayout.NORTH);
        painel.add(rotulo(descricao, TEXTO_SECUNDARIO, Font.PLAIN, 13), BorderLayout.CENTER);
        return painel;
    }

    static JPanel secao(String titulo) {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINHA),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        painel.add(rotulo(titulo, TEXTO, Font.BOLD, 15), BorderLayout.NORTH);
        return painel;
    }

    static JLabel rotulo(String texto, Color cor, int estilo, float tamanho) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setForeground(cor);
        rotulo.setFont(rotulo.getFont().deriveFont(estilo, tamanho));
        return rotulo;
    }

    static JButton botao(String texto, boolean principal) {
        JButton botao = new JButton(texto);
        botao.setContentAreaFilled(false);
        botao.setOpaque(true);
        if (principal) {
            botao.setBackground(AZUL);
            botao.setForeground(Color.WHITE);
            botao.addPropertyChangeListener("enabled", new PropertyChangeListener() {
                @Override
                public void propertyChange(PropertyChangeEvent evento) {
                    botao.setBackground(botao.isEnabled() ? AZUL : new Color(0xEDF2F8));
                }
            });
        } else {
            botao.setBackground(new Color(0xF4F7FC));
            botao.setForeground(TEXTO);
        }
        botao.setFont(botao.getFont().deriveFont(Font.BOLD, 13f));
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(principal ? AZUL : LINHA),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        return botao;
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
        tabela.setRowHeight(25);
        tabela.setGridColor(LINHA);
        tabela.setShowVerticalLines(false);
        tabela.setForeground(TEXTO);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setSelectionBackground(new Color(0xDFECFD));
        tabela.setSelectionForeground(TEXTO);

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setBackground(new Color(0xEAF0F8));
        cabecalho.setForeground(TEXTO);
        cabecalho.setFont(cabecalho.getFont().deriveFont(Font.BOLD));
        cabecalho.setPreferredSize(new Dimension(0, 27));
        cabecalho.setReorderingAllowed(false);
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
