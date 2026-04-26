package com.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Shape;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.model.form.Form;
import com.model.form.FormComposite;

/**
 * Panneau representant un prototype de forme glissable dans la barre d'outils.
 */
public class FormPanel extends JPanel {

    /** Prototype de forme affiche dans la vignette. */
    private Form formPrototype;
    /** Indique si la souris survole la vignette. */
    private boolean hovered;
    /** Reference vers le canevas principal. */
    private final WhiteboardPanel whiteboard;
    /** Indique qu'un glisser-deposer est en cours. */
    private boolean dragging;

    /**
     * Cree un panneau representant un prototype glissable.
     *
     * @param whiteboard canevas cible pour le glisser-deposer
     */
    public FormPanel(WhiteboardPanel whiteboard) {
        this.whiteboard = whiteboard;

        this.setPreferredSize(new Dimension(92, 92));
        this.setMaximumSize(new Dimension(92, 92));
        this.setMinimumSize(new Dimension(92, 92));
        this.setOpaque(false);
        this.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                dragging = true;
                whiteboard.startToolbarDrag(formPrototype);
                updateWhiteboardGhost();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragging) {
                    updateWhiteboardGhost();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!dragging) {
                    return;
                }

                updateWhiteboardGhost();
                Point screenPoint = MouseInfo.getPointerInfo().getLocation();

                if (whiteboard.isPointInTrash(screenPoint)) {
                    whiteboard.executeDeletePrototypeFromToolbar(formPrototype);
                    whiteboard.cancelToolbarDrag();
                } else {
                    Point whiteboardPoint = new Point(screenPoint);
                    SwingUtilities.convertPointFromScreen(whiteboardPoint, whiteboard);

                    if (whiteboard.contains(whiteboardPoint)) {
                        MouseEvent releaseEvent = new MouseEvent(
                            whiteboard,
                            MouseEvent.MOUSE_RELEASED,
                            System.currentTimeMillis(),
                            0,
                            whiteboardPoint.x,
                            whiteboardPoint.y,
                            1,
                            false
                        );

                        for (java.awt.event.MouseListener listener : whiteboard.getMouseListeners()) {
                            listener.mouseReleased(releaseEvent);
                        }
                    } else {
                        whiteboard.cancelToolbarDrag();
                    }
                }

                dragging = false;
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    /**
     * Definit la forme prototype a afficher.
     *
     * @param prototype prototype graphique
     * @param name nom logique du prototype
     */
    public void setShape(Form prototype, String name) {
        this.formPrototype = prototype;
        repaint();
    }

    private void updateWhiteboardGhost() {
        Point screenPoint = MouseInfo.getPointerInfo().getLocation();
        whiteboard.updateGhostLocation(screenPoint);
    }

    /**
     * Dessine la carte visuelle du prototype.
     *
     * @param g contexte graphique
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (formPrototype == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color cardColor = hovered ? new Color(232, 240, 249) : new Color(248, 250, 252);
        Color borderColor = hovered ? new Color(74, 128, 185) : new Color(190, 198, 210);

        g2d.setColor(cardColor);
        g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 16, 16);
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(1.4f));
        g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 16, 16);

        Shape shapeToDraw = formPrototype.draw();
        if (shapeToDraw != null) {
            Rectangle2D bounds = shapeToDraw.getBounds2D();
            double availableWidth = getWidth() - 26.0;
            double availableHeight = getHeight() - 26.0;

            double scaleX = availableWidth / Math.max(bounds.getWidth(), 1.0);
            double scaleY = availableHeight / Math.max(bounds.getHeight(), 1.0);
            double scale = Math.min(scaleX, scaleY);

            if (!Double.isFinite(scale) || scale <= 0.0) {
                scale = 1.0;
            }

            double tx = (getWidth() - (bounds.getWidth() * scale)) / 2.0 - (bounds.getX() * scale);
            double ty = (getHeight() - (bounds.getHeight() * scale)) / 2.0 - (bounds.getY() * scale);

            AffineTransform transform = AffineTransform.getTranslateInstance(tx, ty);
            transform.scale(scale, scale);

            drawFormRecursive(g2d, formPrototype, transform);
        }

        g2d.dispose();
    }

    private void drawFormRecursive(Graphics2D g2d, Form form, AffineTransform transform) {
        if (form instanceof FormComposite composite) {
            for (Form child : composite.getChildren()) {
                drawFormRecursive(g2d, child, transform);
            }
        } else {
            Shape shape = form.draw();
            if (shape != null) {
                Shape transformedShape = transform.createTransformedShape(shape);
                Color color = form.getColor();
                g2d.setColor(color != null ? color : Color.GRAY);
                g2d.fill(transformedShape);
                g2d.setColor(new Color(33, 37, 43));
                g2d.setStroke(new BasicStroke(1.2f));
                g2d.draw(transformedShape);
            }
        }
    }
}
