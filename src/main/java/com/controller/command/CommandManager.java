package com.controller.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Gere l'historique d'execution des commandes pour annuler et retablir.
 */
public class CommandManager {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /**
     * Execute et enregistre une commande.
     *
     * @param cmd commande a executer
     */
    public void execute(Command cmd) {
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
    }

    /**
     * Enregistre une commande deja appliquee a l'exterieur.
     *
     * @param cmd commande executee a stocker dans l'historique
     */
    public void recordExecuted(Command cmd) {
        undoStack.push(cmd);
        redoStack.clear();
    }

    /**
     * Annule la derniere commande lorsque c'est possible.
     */
    public void undo() {
        if (undoStack.isEmpty()) {
            return;
        }
        Command cmd = undoStack.pop();
        cmd.undo();
        redoStack.push(cmd);
    }

    /**
     * Retablit la derniere commande annulee lorsque c'est possible.
     */
    public void redo() {
        if (redoStack.isEmpty()) {
            return;
        }
        Command cmd = redoStack.pop();
        cmd.execute();
        undoStack.push(cmd);
    }

    /**
     * Efface l'historique d'annulation et de retablissement.
     */
    public void clearHistory() {
        undoStack.clear();
        redoStack.clear();
    }
}
