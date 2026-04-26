package com.model.memento;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.model.form.Form;

/**
 * Memento immutable contenant un snapshot d'une liste de formes.
 */
public final class FormListMemento implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Form> formsSnapshot;

    /**
     * Cree un memento a partir d'un snapshot de formes.
     *
     * @param formsSnapshot snapshot a conserver
     */
    public FormListMemento(List<Form> formsSnapshot) {
        this.formsSnapshot = new ArrayList<>(formsSnapshot);
    }

    /**
     * Retourne une copie du snapshot memorise.
     *
     * @return copie du snapshot
     */
    public List<Form> getFormsSnapshot() {
        return new ArrayList<>(formsSnapshot);
    }
}