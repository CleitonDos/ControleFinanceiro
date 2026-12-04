package controlefinanceiro.componentes;

import javax.swing.*;
import java.awt.*;

public class CardArredondado extends JPanel {
    private Color corFundo;
    private Color corBorda;
    private int raio;

    public CardArredondado(Color corFundo, Color corBorda, int raio) {
        this.corFundo = corFundo;
        this.corBorda = corBorda;
        this.raio = raio;
        setOpaque(false); 
    }

    public void setCores(Color corFundo, Color corBorda) {
        this.corFundo = corFundo;
        this.corBorda = corBorda;
        repaint(); 
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Desenha o fundo
        g2.setColor(corFundo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        
        // Desenha a borda sutil
        if (corBorda != null) {
            g2.setColor(corBorda);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        }
    }
}