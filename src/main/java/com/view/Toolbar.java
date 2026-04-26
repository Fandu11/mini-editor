package com.view;

import java.util.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;

import com.model.ToolbarData;
import com.model.form.AbstractForm;
import com.model.form.Form;
import com.model.form.RegularPolygon;

/**
 * Barre d'outils verticale affichant des prototypes de formes glissables.
 */
public class Toolbar{

    // Barre d'outils verticale qui contient les formes cliquables.
    private final JToolBar toolbar;
    private final List<Form> forms;
    private final WhiteboardPanel whiteboard;
    private final ToolbarData model;
    private JPanel formsContainer;
    private JScrollPane formsScrollPane;
    private JLabel title;
    private JButton trashButton;

    /**
     * Cree la barre d'outils et charge les prototypes persistants.
     *
     * @param whiteboard panneau tableau blanc cible
     * @param model donnees de la toolbar (source des prototypes)
     */
    public Toolbar(WhiteboardPanel whiteboard, ToolbarData model) {
        this.toolbar = new JToolBar(JToolBar.VERTICAL);
        this.model = model;
        this.forms = model.getPrototypes();
        this.whiteboard = whiteboard;
        this.initToolbar();
    }

    private void initToolbar() {

        // Configuration visuelle globale de la toolbar.
        toolbar.setFloatable(false);
        toolbar.setLayout(new BorderLayout(0, 10));
        toolbar.setBackground(new Color(240, 244, 248));
        toolbar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Titre de section affiché en haut de la barre.
        title = new JLabel("Formes");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(new Color(48, 55, 66));
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.CENTER);
        toolbar.add(titlePanel, BorderLayout.NORTH);

        // Liste de formes scrollable au centre.
        formsContainer = new JPanel();
        formsContainer.setOpaque(false);
        formsContainer.setLayout(new BoxLayout(formsContainer, BoxLayout.Y_AXIS));

        formsScrollPane = new JScrollPane(formsContainer);
        formsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        formsScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formsScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel scrollWrapper = new JPanel(new BorderLayout());
        scrollWrapper.setOpaque(false);
        scrollWrapper.add(formsScrollPane, BorderLayout.CENTER);
        toolbar.add(scrollWrapper, BorderLayout.CENTER);

        // Trash fixe en bas (hors zone de scroll).
        trashButton = new JButton("Trash");
        trashButton.setPreferredSize(new Dimension(120, 56));
        trashButton.setMaximumSize(new Dimension(140, 64));
        trashButton.setMinimumSize(new Dimension(120, 56));
        trashButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        trashButton.setBackground(new Color(255, 235, 235));
        trashButton.setForeground(new Color(150, 35, 35));
        JPanel trashPanel = new JPanel();
        trashPanel.setOpaque(false);
        trashPanel.setLayout(new BoxLayout(trashPanel, BoxLayout.Y_AXIS));
        trashButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        trashPanel.add(trashButton);
        toolbar.add(trashPanel, BorderLayout.SOUTH);

        // Initialiser les prototypes depuis le modele
        model.initializePrototypes();
        model.savePrototypes();

        rebuildToolbar();
    }

    /**
     * Reconstruit les panneaux de formes affiches dans la barre.
     */
    public void addShapePanels() {
        rebuildToolbar();
    }

    /**
     * Ajoute un prototype clone dans la barre d'outils.
     *
     * @param prototype prototype source
     */
    public void addPrototype(Form prototype) {
        // On crée un nouveau clone pour que le prototype de la toolbar 
        // soit indépendant de l'objet qui était sur le dessin
        Form newProto = prototype.cloneForm();
        
        // On remet sa position à 0,0 pour l'affichage dans la vignette
        if (newProto instanceof AbstractForm af) {
            af.setPositionX(0);
            af.setPositionY(0);
        }

        forms.add(newProto);
        model.ensureDefaultPrototypesFirst();
        rebuildToolbar();
        model.savePrototypes();
    }

    /**
     * Supprime un prototype de la barre d'outils.
     *
     * @param prototype prototype a supprimer
     */
    public void removePrototype(Form prototype) {
        if (prototype == null) {
            return;
        }

        if (forms.remove(prototype)) {
            model.ensureDefaultPrototypesFirst();
            rebuildToolbar();
            model.savePrototypes();
        }
    }

    private void rebuildToolbar() {
        formsContainer.removeAll();

        for (int i = 0; i < forms.size(); i++) {
            Form form = forms.get(i);
            FormPanel panel = new FormPanel(whiteboard);

            String name = form instanceof RegularPolygon ? "Polygone" : "Rectangle";
            panel.setShape(form, name);
            panel.setAlignmentX(Component.CENTER_ALIGNMENT);
            formsContainer.add(panel);

            if (i < forms.size() - 1) {
                formsContainer.add(Box.createVerticalStrut(12));
            }
        }

        formsContainer.revalidate();
        formsContainer.repaint();
        toolbar.revalidate();
        toolbar.repaint();
    }

    /**
     * Indique si un point ecran est dans la zone de corbeille.
     *
     * @param screenPoint point en coordonnees ecran
     * @return {@code true} si le point est dans la corbeille
     */
    public boolean isPointInTrash(Point screenPoint) {
        return isPointInsideComponent(screenPoint, trashButton);
    }

    /**
     * Indique si un point ecran est dans la barre d'outils.
     *
     * @param screenPoint point en coordonnees ecran
     * @return {@code true} si le point est dans la barre
     */
    public boolean isPointInToolbar(Point screenPoint) {
        if (screenPoint == null) {
            return false;
        }

        Point toolbarPoint = new Point(screenPoint);
        SwingUtilities.convertPointFromScreen(toolbarPoint, toolbar);
        return toolbar.contains(toolbarPoint);
    }

    private boolean isPointInsideComponent(Point screenPoint, Component component) {
        if (screenPoint == null || component == null || !component.isShowing()) {
            return false;
        }

        Point componentPoint = new Point(screenPoint);
        SwingUtilities.convertPointFromScreen(componentPoint, component);
        return component.contains(componentPoint);
    }

    /**
     * @return liste des prototypes disponibles
     */
    public List<Form> getPrototypes() {
        return forms;
    }

    /**
     * Rafraichit la barre d'outils apres execution d'une commande.
     */
    public void refreshAfterCommand() {
        model.ensureDefaultPrototypesFirst();
        rebuildToolbar();
        model.savePrototypes();
    }

    // Expose la toolbar au reste de l'interface (App/JFrame).
    /**
     * Retourne le composant Swing de barre d'outils.
     *
     * @return barre d'outils Swing
     */
    public JToolBar getToolbar() {
        return toolbar;
    }

}
