package com.controller.command;

import java.util.List;

import com.model.form.Form;

/**
 * Commande qui supprime un prototype de la barre d'outils.
 */
public class DeletePrototypeCommand implements Command {

    private final List<Form> toolbarForms;
    private final Form prototype;
    private final int index;
    private final Runnable toolbarRefresh;

    /**
     * Cree une commande de suppression d'un prototype.
     *
     * @param toolbarForms liste des prototypes
     * @param prototype prototype a supprimer
     * @param toolbarRefresh callback de rafraichissement de la barre d'outils
     */
    public DeletePrototypeCommand(List<Form> toolbarForms, Form prototype, Runnable toolbarRefresh) {
        this.toolbarForms = toolbarForms;
        this.prototype = prototype;
        this.toolbarRefresh = toolbarRefresh;
        this.index = toolbarForms.indexOf(prototype);
    }

    /**
     * Supprime le prototype cible.
     */
    @Override
    public void execute() {
        toolbarForms.remove(prototype);
        toolbarRefresh.run();
    }

    /**
     * Reinsere le prototype a sa position initiale si possible.
     */
    @Override
    public void undo() {
        if (index >= 0 && index <= toolbarForms.size()) {
            toolbarForms.add(index, prototype);
        } else {
            toolbarForms.add(prototype);
        }
        toolbarRefresh.run();
    }
}