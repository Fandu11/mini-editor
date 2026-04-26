package com.controller.command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.model.form.Form;

/**
 * Commande qui supprime un ensemble de formes en conservant les indices d'insertion pour l'annulation.
 */
public class DeleteFormsCommand implements Command {

    private static final class RemovedForm {
        private final Form form;
        private final int index;

        private RemovedForm(Form form, int index) {
            this.form = form;
            this.index = index;
        }
    }

    private final List<Form> forms;
    private final List<RemovedForm> removedForms;

    /**
     * Cree une commande de suppression multiple.
     *
     * @param forms liste de formes du canevas
     * @param toRemove formes a supprimer
     */
    public DeleteFormsCommand(List<Form> forms, List<Form> toRemove) {
        this.forms = forms;
        this.removedForms = new ArrayList<>();
        for (Form form : toRemove) {
            int index = forms.indexOf(form);
            if (index >= 0) {
                removedForms.add(new RemovedForm(form, index));
            }
        }
    }

    /**
     * Supprime les formes memorisees.
     */
    @Override
    public void execute() {
        removedForms.stream()
                .sorted(Comparator.comparingInt((RemovedForm rf) -> rf.index).reversed())
                .forEach(rf -> forms.remove(rf.index));
    }

    /**
     * Reinsere les formes supprimees a leurs positions d'origine.
     */
    @Override
    public void undo() {
        removedForms.stream()
                .sorted(Comparator.comparingInt(rf -> rf.index))
                .forEach(rf -> forms.add(Math.min(rf.index, forms.size()), rf.form));
    }
}
