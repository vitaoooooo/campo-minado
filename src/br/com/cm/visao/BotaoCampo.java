package br.com.cm.visao;

import br.com.cm.modelo.Campo;
import br.com.cm.modelo.CampoEvento;
import br.com.cm.modelo.CampoObservador;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SuppressWarnings("serial")
public class BotaoCampo extends JButton implements CampoObservador, MouseListener {

    private final Color BG_PADRAO = new Color(184, 184, 184);
    private final Color BG_MARCADO = new Color(8, 179, 247);
    private final Color BG_EXPLODIR = new Color(189, 66, 68);
    private final Color TEXTO_VERDE = new Color(0, 100, 0);
    private static final int TAMANHO_PADRAO_ICONE = 20;
    private static final int TAMANHO_MINIMO_ICONE = 16;
    private static final int MARGEM_ICONE = 8;

    private final Campo campo;

    public BotaoCampo(Campo campo) {
        this.campo = campo;
        setBackground(BG_PADRAO);
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setHorizontalAlignment(SwingConstants.CENTER);
        setVerticalAlignment(SwingConstants.CENTER);
        setBorder(BorderFactory.createBevelBorder(0));

        addMouseListener(this);
        campo.registrarObservador(this);
    }

    @Override
    public void eventoOcorreu(Campo campo, CampoEvento evento) {
        switch (evento) {
            case ABRIR:
                aplicarEstiloAbrir();
                break;
            case MARCAR:
                aplicarEstiloMarcar();
                break;
            case EXPLODIR:
                aplicarEstiloExplodir();
                break;
            default:
                aplicarEstiloPadrao();
        }

        SwingUtilities.invokeLater(() -> {
            revalidate();
            repaint();
        });
    }

    private void aplicarEstiloPadrao() {
        setBackground(BG_PADRAO);
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setBorder(BorderFactory.createBevelBorder(0));
        setIcon(null);
        setText("");
    }

    private void aplicarEstiloExplodir() {
        setIcon(criarIcone("bomba.png"));
        setText("");
        setBackground(BG_EXPLODIR);
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setBorder(null);
    }

    private void aplicarEstiloMarcar() {
        setIcon(criarIcone("bandeira.png"));
        setText("");
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setBorder(BorderFactory.createBevelBorder(0));
    }

    private void aplicarEstiloAbrir() {
        setIcon(null);
        setText("");
        setBackground(BG_PADRAO);
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setBorder(BorderFactory.createLineBorder(Color.GRAY));

        if (campo.isMinado()) {
            setIcon(criarIcone("bomba.png"));
            return;
        }

        switch (campo.minasNaVizinhanca()) {
            case 1:
                setForeground(TEXTO_VERDE);
                break;
            case 2:
                setForeground(Color.BLUE);
                break;
            case 3:
                setForeground(Color.YELLOW);
                break;
            case 4:
            case 5:
            case 6:
                setForeground(Color.RED);
                break;
            default:
                setForeground(Color.PINK);
        }

        String valor = !campo.vizinhancaSegura() ? campo.minasNaVizinhanca() + "" : "";
        setText(valor);
    }

    private ImageIcon criarIcone(String nomeArquivo) {
        int tamanho = calcularTamanhoIcone();
        BufferedImage imagemOriginal = carregarImagem(nomeArquivo);
        if (imagemOriginal == null) {
            imagemOriginal = nomeArquivo.equals("bomba.png")
                    ? criarIconeBomba(tamanho)
                    : criarIconeBandeira(tamanho);
        }

        Image imagem = imagemOriginal.getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
        return new ImageIcon(imagem);
    }

    private BufferedImage carregarImagem(String nomeArquivo) {
        try {
            var recursoRaiz = getClass().getResource("/" + nomeArquivo);
            if (recursoRaiz != null) {
                return ImageIO.read(recursoRaiz);
            }

            var recursoPasta = getClass().getResource("/resources/" + nomeArquivo);
            if (recursoPasta != null) {
                return ImageIO.read(recursoPasta);
            }

            Path caminhoProjeto = Path.of("src", "resources", nomeArquivo);
            if (Files.exists(caminhoProjeto)) {
                return ImageIO.read(caminhoProjeto.toFile());
            }
        } catch (IOException ignored) {
        }

        return null;
    }

    private int calcularTamanhoIcone() {
        int largura = getWidth();
        int altura = getHeight();

        if (largura <= 0 || altura <= 0) {
            return TAMANHO_PADRAO_ICONE;
        }

        int base = Math.min(largura, altura);
        int tamanhoCalculado = base - MARGEM_ICONE;
        return Math.max(TAMANHO_MINIMO_ICONE, tamanhoCalculado);
    }

    private BufferedImage criarIconeBomba(int tamanho) {
        BufferedImage imagem = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagem.createGraphics();
        configurarQualidade(g2);

        int centro = tamanho / 2;
        int diametro = Math.max(8, (int) (tamanho * 0.58));
        int raio = diametro / 2;
        int corpoX = centro - raio;
        int corpoY = centro - raio + 1;

        g2.setColor(new Color(45, 45, 45));
        g2.fill(new Ellipse2D.Double(corpoX, corpoY, diametro, diametro));

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(Math.max(1.5f, tamanho / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(corpoX, corpoY, diametro, diametro));

        int basePavioX = centro + Math.max(1, raio / 3);
        int basePavioY = corpoY + Math.max(1, raio / 5);
        int topoPavioX = basePavioX + Math.max(2, tamanho / 6);
        int topoPavioY = basePavioY - Math.max(3, tamanho / 4);

        g2.setColor(new Color(120, 80, 45));
        g2.drawArc(basePavioX - 1, topoPavioY, Math.max(4, tamanho / 3), Math.max(6, tamanho / 2), 120, 70);

        int brilhoDiametro = Math.max(3, tamanho / 5);
        g2.setColor(new Color(235, 235, 235, 220));
        g2.fill(new Ellipse2D.Double(corpoX + raio / 3.0, corpoY + raio / 3.0, brilhoDiametro, brilhoDiametro));

        int sombraDiametro = Math.max(4, tamanho / 4);
        g2.setColor(new Color(20, 20, 20, 120));
        g2.fill(new Ellipse2D.Double(corpoX + diametro - sombraDiametro - 1, corpoY + diametro - sombraDiametro, sombraDiametro, sombraDiametro));

        int faisca = Math.max(2, tamanho / 7);
        g2.setColor(new Color(255, 170, 30));
        g2.fill(new Ellipse2D.Double(topoPavioX - faisca / 2.0, topoPavioY - faisca / 2.0, faisca, faisca));
        g2.setColor(new Color(255, 220, 90, 180));
        g2.drawLine(topoPavioX - faisca, topoPavioY, topoPavioX + faisca, topoPavioY);
        g2.drawLine(topoPavioX, topoPavioY - faisca, topoPavioX, topoPavioY + faisca);

        g2.dispose();
        return imagem;
    }

    private BufferedImage criarIconeBandeira(int tamanho) {
        BufferedImage imagem = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagem.createGraphics();
        configurarQualidade(g2);

        int mastroX = tamanho / 3;
        int topoY = Math.max(1, tamanho / 8);
        int baseY = tamanho - 2;

        g2.setColor(new Color(80, 80, 80));
        g2.setStroke(new BasicStroke(Math.max(2f, tamanho / 8f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(mastroX, topoY, mastroX, baseY - 2);

        Polygon bandeira = new Polygon();
        bandeira.addPoint(mastroX + 1, topoY + 1);
        bandeira.addPoint(tamanho - 2, tamanho / 3);
        bandeira.addPoint(mastroX + 1, (tamanho / 2) + 1);

        g2.setColor(new Color(220, 40, 40));
        g2.fillPolygon(bandeira);

        g2.setColor(new Color(110, 70, 35));
        g2.drawLine(mastroX - 3, baseY, mastroX + tamanho / 3, baseY);

        g2.dispose();
        return imagem;
    }

    private void configurarQualidade(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            campo.abrir();
        } else {
            campo.alternarMarcacao();
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}
}
