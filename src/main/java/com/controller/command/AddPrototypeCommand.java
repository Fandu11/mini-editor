package com.controller.command;

import java.util.List;

import com.model.form.AbstractForm;
import com.model.form.Form;

/**
 * Commande qui ajoute un prototype clone a la barre d'outils.
 */
public class AddPrototypeCommand implements Command {

    private final List<Form> toolbarForms;
    private final Form prototype;
    private final Runnable toolbarRefresh;

    /**
     * Cree une commande d'ajout de prototype dans la barre d'outils.
     *
     * @param toolbarForms liste des prototypes de la barre d'outils
     * @param sourcePrototype prototype source a cloner
     * @param toolbarRefresh callback de rafraichissement de la barre d'outils
     */
    public AddPrototypeCommand(List<Form> toolbarForms, Form sourcePrototype, Runnable toolbarRefresh) {
        this.toolbarForms = toolbarForms;
        this.toolbarRefresh = toolbarRefresh;

        Form clonedPrototype = sourcePrototype.cloneForm();
        if (clonedPrototype instanceof AbstractForm af) {
            af.setPositionX(0);
            af.setPositionY(0);
        }
        this.prototype = clonedPrototype;
    }

    /**
     * Ajoute le prototype clone dans la barre d'outils.
     */
    @Override
    public void execute() {
        toolbarForms.add(prototype);
        toolbarRefresh.run();
    }

    /**
     * Annule l'ajout du prototype clone.
     */
    @Override
    public void undo() {
        toolbarForms.remove(prototype);
        toolbarRefresh.run();
    }
}
