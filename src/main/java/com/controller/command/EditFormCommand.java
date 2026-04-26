package com.controller.command;

import com.model.form.Form;

/**
 * Commande qui applique a une forme un changement d'etat capture.
 */
public class EditFormCommand implements Command {

    private final Form form;
    private final FormState before;
    private final FormState after;

    /**
     * Cree une commande de modification d'une forme via snapshots d'etat.
     *
     * @param form forme cible
     * @param before etat avant modification
     * @param after etat apres modification
     */
    public EditFormCommand(Form form, FormState before, FormState after) {
        this.form = form;
        this.before = before.copy();
        this.after = after.copy();
    }

    /**
     * Applique l'etat final sur la forme.
     */
    @Override
    public void execute() {
        FormStateUtil.apply(form, after);
    }

    /**
     * Restaure l'etat initial de la forme.
     */
    @Override
    public void undo() {
        FormStateUtil.apply(form, before);
    }
}
