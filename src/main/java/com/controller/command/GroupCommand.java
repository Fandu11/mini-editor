package com.controller.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.model.form.Form;
import com.model.form.FormComposite;

/**
 * Commande qui regroupe les formes selectionnees dans un composite.
 */
public class GroupCommand implements Command {

    private final List<Form> forms;
    private final List<Form> selectedForms;
    private final SelectionViewBridge viewBridge;
    private FormComposite group;

    /**
     * Cree une commande de groupement.
     *
     * @param forms liste de formes du canevas
     * @param selectedForms formes selectionnees
     * @param viewBridge pont de mise a jour de la selection et du rendu
     */
    public GroupCommand(List<Form> forms, List<Form> selectedForms, SelectionViewBridge viewBridge) {
        this.forms = forms;
        this.selectedForms = new ArrayList<>(selectedForms);
        this.viewBridge = viewBridge;
    }

    /**
     * Regroupe la selection courante dans un composite.
     */
    @Override
    public void execute() {
        if (selectedForms.size() < 2) {
            return;
        }

        if (group == null) {
            group = new FormComposite();
            for (Form form : selectedForms) {
                group.add(form);
            }
            group.addObserver(() -> viewBridge.repaintView());
        }

        forms.removeAll(selectedForms);
        forms.add(group);

        viewBridge.replaceSelection(Collections.singletonList(group));
        viewBridge.repaintView();
    }

    /**
     * Annule le groupement et restaure les formes individuelles.
     */
    @Override
    public void undo() {
        if (group == null) {
            return;
        }

        forms.remove(group);
        forms.addAll(selectedForms);

        viewBridge.replaceSelection(selectedForms);
        viewBridge.repaintView();
    }
}
