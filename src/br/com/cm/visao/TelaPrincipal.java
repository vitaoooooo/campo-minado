package br.com.cm.visao;

import br.com.cm.modelo.Tabuleiro;

import javax.swing.*;

@SuppressWarnings("serial")
public class TelaPrincipal extends JFrame {

    private final Tabuleiro tabuleiro;

    public TelaPrincipal() {
        this.tabuleiro = new Tabuleiro(16, 30,50);
        PainelTabuleiro painelTabuleiro = new PainelTabuleiro(tabuleiro);

        add(painelTabuleiro);

        setTitle("Campo Minado");
        setSize(690,438);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    public void reiniciarJogo() {
        tabuleiro.reiniciar();
    }

    public void voltarAoMenu() {
        dispose();
        new TelaInicial();
    }



    public static void main(String[] args) {

        new TelaInicial();
    }

}
