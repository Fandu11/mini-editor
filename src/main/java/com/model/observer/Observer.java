package com.model.observer;

/**
 * Callback d'observateur utilise pour reagir aux changements du modele.
 */
public interface Observer {

    /**
     * Appelee lorsqu'un objet observe a change.
     */
    void update();
}