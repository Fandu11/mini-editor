package com;

import java.awt.BorderLayout;
import java.awt.Dimension;

import com.controller.WhiteboardController;
import com.model.WhiteboardModel;
import com.view.DragOverlayPanel;
import com.view.Toolbar;
import com.view.MenuBar;
import com.view.WhiteboardPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Point d'entree de l'application.
 *
 * <p>Cree la fenetre principale et relie le tableau blanc, la barre d'outils et le menu.
 */
public class App {

    /**
     * Lance l'editeur graphique.
     *
     * @param args arguments de ligne de commande (non utilises)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Micro-editeur");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.setPreferredSize(new Dimension(1000, 500));

            // 1. On recupere l'instance unique du modele
            WhiteboardModel model = WhiteboardModel.getInstance();
            WhiteboardPanel whiteboard = new WhiteboardPanel(model);
            WhiteboardController controller = new WhiteboardController(model, whiteboard);
            DragOverlayPanel dragOverlay = new DragOverlayPanel();

            // 2. On cree la toolbar en lui donnant le whiteboard et le modele
            Toolbar toolbar = new Toolbar(whiteboard, model);

            // 3. Connexion bidirectionnelle pour permettre les interactions drag/drop.
            whiteboard.setToolbar(toolbar);
            whiteboard.setDragOverlay(dragOverlay);

            frame.setJMenuBar(new MenuBar(controller).getMenubar());

            // On reutilise l'objet toolbar cree plus haut.
            frame.add(toolbar.getToolbar(), BorderLayout.WEST);
            frame.add(whiteboard, BorderLayout.CENTER);
            frame.setGlassPane(dragOverlay);
            dragOverlay.setVisible(true);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

}
