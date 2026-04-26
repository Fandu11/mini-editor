package com.model.memento;

import java.util.ArrayList;
import java.util.List;

import com.model.form.Form;

/**
 * Originator du pattern Memento pour l'etat d'une liste de formes.
 */
public final class FormListOriginator {

    private List<Form> forms = new ArrayList<>();

    /**
     * Definit l'etat courant de l'originator.
     *
     * @param forms nouvelles formes a memoriser
     */
    public void setState(List<Form> forms) {
        this.forms = new ArrayList<>(forms);
    }

    /**
     * Retourne une copie de l'etat courant.
     *
     * @return copie de l'etat
     */
    public List<Form> getState() {
        return new ArrayList<>(forms);
    }

    /**
     * Cree un memento a partir de l'etat courant.
     *
     * @return memento contenant l'etat courant
     */
    public FormListMemento saveToMemento() {
        return new FormListMemento(forms);
    }

    /**
     * Restaure l'etat a partir d'un memento.
     *
     * @param memento memento source
     */
    public void restoreFromMemento(FormListMemento memento) {
        this.forms = memento.getFormsSnapshot();
    }
}