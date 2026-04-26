package com.controller.command;

/**
 * Action reversible utilisee par le gestionnaire de commandes.
 */
public interface Command {

    /**
     * Execute la commande.
     */
    void execute();

    /**
     * Annule la commande.
     */
    void undo();
}
