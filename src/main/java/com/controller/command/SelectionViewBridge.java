package com.controller.command;

import java.util.List;

import com.model.form.Form;

/**
 * Pont minimal pour appliquer des effets de selection/rendu sans lier le modele a Swing.
 */
public interface SelectionViewBridge {

    /**
     * Remplace la selection courante.
     *
     * @param selection nouvelle selection
     */
    void replaceSelection(List<Form> selection);

    /**
     * Demande un rafraichissement visuel.
     */
    void repaintView();
}
