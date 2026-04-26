package com.controller;

import java.io.File;
import java.io.IOException;

import com.model.WhiteboardModel;
import com.view.WhiteboardPanel;

/**
 * Controleur central des actions globales appliquees au tableau blanc.
 */
public class WhiteboardController {

    private final WhiteboardModel model;
    private final WhiteboardPanel whiteboard;

    /**
     * Cree un controleur relie au panneau de tableau blanc.
     *
     * @param model modele principal du tableau blanc
     * @param whiteboard vue principale du canevas
     */
    public WhiteboardController(WhiteboardModel model, WhiteboardPanel whiteboard) {
        this.model = model;
        this.whiteboard = whiteboard;
    }

    /**
     * Sauvegarde le canevas dans un fichier.
     *
     * @param file fichier de destination
     * @throws IOException en cas d'erreur d'ecriture
     */
    public void saveToFile(File file) throws IOException {
        model.saveToFile(file);
    }

    /**
     * Charge le canevas depuis un fichier.
     *
     * @param file fichier source
     * @throws IOException en cas d'erreur de lecture
     */
    public void loadFromFile(File file) throws IOException {
        model.loadFromFile(file);
        whiteboard.syncViewAfterModelLoad();
    }

    /**
     * Annule la derniere commande executee.
     */
    public void undo() {
        model.getCommandManager().undo();
        whiteboard.syncViewAfterModelHistoryChange();
    }

    /**
     * Retablit la derniere commande annulee.
     */
    public void redo() {
        model.getCommandManager().redo();
        whiteboard.syncViewAfterModelHistoryChange();
    }
}
