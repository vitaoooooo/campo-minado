package br.com.cm.visao;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

@SuppressWarnings("serial")
public class TelaInicial extends JFrame {

    private static final Color VERDE_PRINCIPAL = new Color(47, 122, 72);
    private static final Color VERDE_HOVER = new Color(58, 146, 87);
    private static final Color FUNDO_ESCURO = new Color(18, 33, 27);
    private static final Color FUNDO_CLARO = new Color(38, 64, 52);
    private static final Color CARTAO = new Color(245, 240, 230);
    private static final Color TEXTO = new Color(32, 45, 37);

    public TelaInicial() {
        setTitle("Campo Minado");
        setSize(690, 438);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(criarConteudo());
        setVisible(true);
    }

    private JComponent criarConteudo() {
        PainelFundo fundo = new PainelFundo();
        fundo.setLayout(new GridBagLayout());

        JPanel cartao = new JPanel();
        cartao.setOpaque(false);
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBorder(new EmptyBorder(32, 42, 32, 42));
        cartao.setPreferredSize(new Dimension(360, 250));

        JLabel subtitulo = new JLabel("By Vitor");
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setForeground(new Color(88, 104, 95));
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel titulo = new JLabel("Campo Minado");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("Serif", Font.BOLD, 34));

        JLabel descricao = new JLabel("<html><div style='text-align:center;'>"
                + "Encontre os espacos seguros, marque as minas e tente limpar"
                + " o tabuleiro sem explodir."
                + "</div></html>");
        descricao.setAlignmentX(Component.CENTER_ALIGNMENT);
        descricao.setForeground(new Color(92, 92, 92));
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JButton botaoIniciar = criarBotaoIniciar();

        cartao.add(subtitulo);
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(titulo);
        cartao.add(Box.createVerticalStrut(16));
        cartao.add(descricao);
        cartao.add(Box.createVerticalGlue());
        cartao.add(botaoIniciar);

        JPanel moldura = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 45));
                g2.fillRoundRect(10, 12, getWidth() - 20, getHeight() - 12, 34, 34);
                g2.setColor(CARTAO);
                g2.fillRoundRect(0, 0, getWidth() - 20, getHeight() - 20, 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        moldura.setOpaque(false);
        moldura.setPreferredSize(new Dimension(380, 270));
        moldura.add(cartao);

        fundo.add(moldura);
        return fundo;
    }

    private JButton criarBotaoIniciar() {
        JButton botao = new JButton("Comecar Partida");
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setFont(new Font("SansSerif", Font.BOLD, 18));
        botao.setForeground(Color.WHITE);
        botao.setBackground(VERDE_PRINCIPAL);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setContentAreaFilled(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setMaximumSize(new Dimension(240, 54));
        botao.setPreferredSize(new Dimension(240, 54));

        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botao.setBackground(VERDE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botao.setBackground(VERDE_PRINCIPAL);
            }
        });

        botao.addActionListener(e -> {
            new TelaPrincipal();
            dispose();
        });

        return new BotaoArredondado(botao);
    }

    private static class PainelFundo extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gradiente = new GradientPaint(
                    0, 0, FUNDO_CLARO,
                    getWidth(), getHeight(), FUNDO_ESCURO
            );
            g2.setPaint(gradiente);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(-40, -60, 220, 220);
            g2.setColor(new Color(255, 255, 255, 12));
            g2.fillOval(getWidth() - 180, 30, 160, 160);
            g2.setColor(new Color(255, 220, 140, 28));
            g2.fillOval(getWidth() / 2 - 90, getHeight() - 120, 180, 180);

            g2.dispose();
        }
    }

    private static class BotaoArredondado extends JButton {
        private final JButton base;

        private BotaoArredondado(JButton base) {
            super(base.getText());
            this.base = base;
            setFont(base.getFont());
            setForeground(base.getForeground());
            setBackground(base.getBackground());
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(base.getCursor());
            setAlignmentX(base.getAlignmentX());
            setMaximumSize(base.getMaximumSize());
            setPreferredSize(base.getPreferredSize());

            for (var listener : base.getMouseListeners()) {
                addMouseListener(listener);
            }
            for (var listener : base.getActionListeners()) {
                addActionListener(listener);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));

            g2.setColor(new Color(255, 255, 255, 35));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight() / 2.0, 22, 22));
            g2.dispose();

            super.paintComponent(g);
        }
    }
}
