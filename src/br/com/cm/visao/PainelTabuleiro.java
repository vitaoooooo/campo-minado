package br.com.cm.visao;

import br.com.cm.modelo.Tabuleiro;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
public class PainelTabuleiro extends JPanel {

    public PainelTabuleiro(Tabuleiro tabuleiro){

        setLayout(new GridLayout(tabuleiro.getLinhas(), tabuleiro.getColunas()));

        tabuleiro.paraCada(c -> add(new BotaoCampo(c)));

        tabuleiro.registrarObservador(e -> SwingUtilities.invokeLater(() -> {
            String mensagem = e.isGanhou()
                    ? "Voce ganhou! O que deseja fazer agora?"
                    : "Voce perdeu! O que deseja fazer agora?";

            String[] opcoes = {"Reiniciar", "Menu Principal"};
            int escolha = JOptionPane.showOptionDialog(
                    this,
                    mensagem,
                    "Fim de partida",
                    JOptionPane.DEFAULT_OPTION,
                    e.isGanhou() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE,
                    null,
                    opcoes,
                    opcoes[0]
            );

            var janela = SwingUtilities.getWindowAncestor(this);
            if (janela instanceof TelaPrincipal telaPrincipal) {
                if (escolha == 1) {
                    telaPrincipal.voltarAoMenu();
                } else {
                    telaPrincipal.reiniciarJogo();
                }
            } else if (escolha != 1) {
                tabuleiro.reiniciar();
            } else if (janela != null) {
                janela.dispose();
                new TelaInicial();
            }
        }));
    }
}
