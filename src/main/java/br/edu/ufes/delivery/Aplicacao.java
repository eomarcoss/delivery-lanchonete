package br.edu.ufes.delivery;

import br.edu.ufes.delivery.fluxo.FluxoPedidos;
import br.edu.ufes.delivery.ui.JanelaPedido;
import javax.swing.SwingUtilities;

public final class Aplicacao {
    private Aplicacao() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && "--demo".equals(args[0])) {
            try (FluxoPedidos fluxo = new FluxoPedidos()) {
                Demonstracao.executar(fluxo);
            }
            return;
        }
        if (args.length != 0) {
            throw new IllegalArgumentException("Uso: java -jar delivery-lanchonete.jar [--demo]");
        }

        FluxoPedidos fluxo = new FluxoPedidos();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new JanelaPedido(fluxo).setVisible(true);
                } catch (RuntimeException falha) {
                    fluxo.close();
                    throw falha;
                }
            }
        });
    }
}
