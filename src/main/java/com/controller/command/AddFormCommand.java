package com.controller.command;

import java.util.List;

import com.model.form.Form;

/**
 * Commande qui ajoute une forme a la liste du canevas.
 */
public class AddFormCommand implements Command {

    private final List<Form> forms;
    private final Form form;

    /**
     * Cree une commande d'ajout d'une forme.
     *
     * @param forms liste cible
     * @param form forme a ajouter
     */
    public AddFormCommand(List<Form> forms, Form form) {
        this.forms = forms;
        this.form = form;
    }

    /**
     * Ajoute la forme a la liste cible.
     */
    @Override
    public void execute() {
        forms.add(form);
    }

    /**
     * Retire la forme precedemment ajoutee.
     */
    @Override
    public void undo() {
        forms.remove(form);
    }
}
