package com.view;

import com.controller.WhiteboardController;

import javax.swing.JMenuBar;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.File;
import java.io.IOException;

/**
 * Barre de menu principale exposant les actions sauvegarder/charger et annuler/retablir.
 */
public class MenuBar {

    private final JMenuBar menubar;
    private final WhiteboardController controller;
    
    /**
     * Cree et initialise la barre de menu.
     *
     * @param controller controleur du tableau blanc
     */
    public MenuBar(WhiteboardController controller) {
        this.menubar = new JMenuBar();
        this.controller = controller;
        initMenubar();
    }

    private void initMenubar() {

        JButton saveButton = new JButton("Save as");
        saveButton.addActionListener(e -> openSaveDialog());
        menubar.add(saveButton);

        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(e -> openLoadDialog());
        menubar.add(loadButton);

        JButton undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> controller.undo());
        menubar.add(undoButton);

        JButton redoButton = new JButton("Redo");
        redoButton.addActionListener(e -> controller.redo());
        menubar.add(redoButton);

    }

    /**
     * Retourne la barre de menu Swing.
     *
     * @return barre de menu
     */
    public JMenuBar getMenubar() {
        return menubar;
    }

    private void openSaveDialog() {
        JFileChooser chooser = createChooser();
        if (chooser.showSaveDialog(menubar) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = withDefaultExtension(chooser.getSelectedFile());

        try {
            controller.saveToFile(file);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                menubar,
                "Impossible de sauvegarder le document: " + ex.getMessage(),
                "Erreur de sauvegarde",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void openLoadDialog() {
        JFileChooser chooser = createChooser();
        if (chooser.showOpenDialog(menubar) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            controller.loadFromFile(file);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                menubar,
                "Fichier de sauvegarde invalide: " + ex.getMessage(),
                "Erreur de chargement",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JFileChooser createChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Fichier Micro Editeur (*.medit)", "medit"));
        return chooser;
    }

    private File withDefaultExtension(File file) {
        if (file == null) {
            return null;
        }

        String name = file.getName().toLowerCase();
        if (name.endsWith(".medit")) {
            return file;
        }

        return new File(file.getParentFile(), file.getName() + ".medit");
    }

}
