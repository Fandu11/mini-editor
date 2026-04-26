package com.controller.command;

import java.util.List;

import com.model.form.Form;

/**
 * Commande composite qui cree un prototype de barre d'outils a partir de la selection et
 * supprime les formes originales du canevas.
 */
public class MoveSelectionToToolbarCommand implements Command {

    private final AddPrototypeCommand addPrototypeCommand;
    private final DeleteFormsCommand deleteFormsCommand;

    /**
     * Cree une commande composee de transfert vers la barre d'outils.
     *
     * @param toolbarForms liste des prototypes
     * @param prototypeSource source pour le prototype
     * @param toolbarRefresh callback de rafraichissement de la barre d'outils
     * @param canvasForms liste de formes du canevas
     * @param selectedForms formes selectionnees a retirer du canevas
     */
    public MoveSelectionToToolbarCommand(
        List<Form> toolbarForms,
        Form prototypeSource,
        Runnable toolbarRefresh,
        List<Form> canvasForms,
        List<Form> selectedForms
    ) {
        this.addPrototypeCommand = new AddPrototypeCommand(toolbarForms, prototypeSource, toolbarRefresh);
        this.deleteFormsCommand = new DeleteFormsCommand(canvasForms, selectedForms);
    }

    /**
     * Ajoute le prototype puis supprime la selection du canevas.
     */
    @Override
    public void execute() {
        addPrototypeCommand.execute();
        deleteFormsCommand.execute();
    }

    /**
     * Annule le transfert vers la barre d'outils.
     */
    @Override
    public void undo() {
        deleteFormsCommand.undo();
        addPrototypeCommand.undo();
    }
}
