package com.model;

import java.io.File;
import java.io.IOException;
import java.util.List;

import com.controller.command.CommandManager;
import com.model.form.Form;

/**
 * Interface d'acces aux donnees du whiteboard pour la vue.
 * Permet a la vue de consommer les donnees sans importer WhiteboardModel.
 */
public interface WhiteboardData {

    /**
     * @return liste des formes presentes sur le canevas
     */
    List<Form> getForms();

    /**
     * @return liste des formes actuellement selectionnees
     */
    List<Form> getSelectedForms();

    /**
     * @return gestionnaire de commandes annulation/retablissement
     */
    CommandManager getCommandManager();

    /**
     * Sauvegarde les formes du modele dans un fichier.
     *
     * @param file fichier cible
     * @throws IOException en cas d'erreur d'ecriture
     */
    void saveToFile(File file) throws IOException;

    /**
     * Charge les formes depuis un fichier et reinitialise selection/historique.
     *
     * @param file fichier source
     * @throws IOException en cas d'erreur de lecture
     */
    void loadFromFile(File file) throws IOException;
}
