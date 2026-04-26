package com.controller.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.model.form.Form;
import com.model.form.FormComposite;

/**
 * Commande qui remplace un composite par ses formes enfants.
 */
public class UngroupCommand implements Command {

    private final List<Form> forms;
    private final SelectionViewBridge viewBridge;
    private final FormComposite group;
    private final List<Form> children;
    private int groupIndex = -1;

    /**
     * Cree une commande de degroupement.
     *
     * @param forms liste de formes du canevas
     * @param group groupe a degrouper
     * @param viewBridge pont de mise a jour de la selection et du rendu
     */
    public UngroupCommand(List<Form> forms, FormComposite group, SelectionViewBridge viewBridge) {
        this.forms = forms;
        this.group = group;
        this.viewBridge = viewBridge;
        this.children = new ArrayList<>(group.getChildren());
    }

    /**
     * Remplace le groupe par ses enfants.
     */
    @Override
    public void execute() {
        groupIndex = forms.indexOf(group);
        if (groupIndex < 0) {
            return;
        }

        forms.remove(groupIndex);
        forms.addAll(groupIndex, children);

        viewBridge.replaceSelection(children);
        viewBridge.repaintView();
    }

    /**
     * Recompose le groupe a partir des enfants.
     */
    @Override
    public void undo() {
        int removeIndex = forms.indexOf(children.get(0));
        if (removeIndex < 0) {
            removeIndex = Math.max(0, groupIndex);
        }

        forms.removeAll(children);
        forms.add(Math.min(removeIndex, forms.size()), group);

        viewBridge.replaceSelection(Collections.singletonList(group));
        viewBridge.repaintView();
    }
}
