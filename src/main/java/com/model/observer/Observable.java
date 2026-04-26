package com.model.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe observable de base implementant un enregistrement simple des observateurs.
 */
public abstract class Observable {
    private transient List<Observer> observers = new ArrayList<>();

    private List<Observer> getObservers() {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        return observers;
    }

    /**
     * Enregistre un observateur s'il n'est pas deja present.
     *
     * @param o observateur a enregistrer
     */
    public void addObserver(Observer o) {
        List<Observer> currentObservers = getObservers();
        if (!currentObservers.contains(o)) {
            currentObservers.add(o);
        }
    }

    /**
     * Desenregistre un observateur.
     *
     * @param o observateur a supprimer
     */
    public void removeObserver(Observer o) {
        getObservers().remove(o);
    }

    /**
     * Notifie tous les observateurs enregistres.
     */
    protected void notifyObservers() {
        for (Observer o : getObservers()) {
            o.update();
        }
    }
}