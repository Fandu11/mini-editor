package com.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;

import javax.swing.JComponent;

/**
 * Composant de vitre utilise pour afficher les apercus de glisser-deposer.
 */
public class DragOverlayPanel extends JComponent {

    /** Forme affichee en apercu pendant le glisser-deposer. */
    private Shape previewShape;
    /** Couleur utilisee pour dessiner l'apercu. */
    private Color previewColor = new Color(90, 120, 170);

    /**
     * Cree un panneau de superposition transparent.
     */
    public DragOverlayPanel() {
        setOpaque(false);
    }

    /**
     * Affiche un apercu de glisser-deposer.
     *
     * @param shape forme a afficher
     * @param color couleur d'affichage
     */
    public void showPreview(Shape shape, Color color) {
        this.previewShape = shape;
        if (color != null) {
            this.previewColor = color;
        }
        repaint();
    }

    /**
     * Efface l'apercu affiche.
     */
    public void clearPreview() {
        this.previewShape = null;
        repaint();
    }

    /**
     * @return {@code true} si un apercu est actuellement present
     */
    public boolean hasPreview() {
        return previewShape != null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (previewShape == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setComposite(AlphaComposite.SrcOver);

        Color fill = new Color(previewColor.getRed(), previewColor.getGreen(), previewColor.getBlue(), 110);
        g2d.setColor(fill);
        g2d.fill(previewShape);

        g2d.setColor(new Color(30, 35, 42));
        g2d.draw(previewShape);

        g2d.dispose();
    }

    /**
     * Rend ce composant transparent aux evenements souris.
     *
     * @param x coordonnee x
     * @param y coordonnee y
     * @return toujours {@code false}
     */
    @Override
    public boolean contains(int x, int y) {
        return false;
    }
}
