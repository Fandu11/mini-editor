package com.model;

import java.util.List;

import com.model.form.Form;

/**
 * Interface d'acces aux prototypes de la toolbar pour la vue.
 * Permet a la vue de consommer les donnees sans importer WhiteboardModel.
 */
public interface ToolbarData {

    /**
     * @return liste des prototypes de la barre d'outils
     */
    List<Form> getPrototypes();

    /**
     * Initialise les prototypes par defaut et les charge s'ils existent.
     */
    void initializePrototypes();

    /**
     * Garantit que rectangle puis polygone sont en tete de la liste de prototypes.
     */
    void ensureDefaultPrototypesFirst();

    /**
     * Persiste les prototypes courants.
     */
    void savePrototypes();
}
