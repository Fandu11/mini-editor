package com.model.tool;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import com.model.memento.FormListMemento;

/**
 * Caretaker charge de persister et relire les mementos de formes.
 */
public final class FormListPersistence {

    /**
     * Ecrit un memento sur disque.
     *
     * @param file fichier de destination
     * @param memento memento a ecrire
     * @throws IOException en cas d'erreur d'ecriture
     */
    public void saveToFile(File file, FormListMemento memento) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(memento);
        }
    }

    /**
     * Lit un objet serialise depuis disque.
     *
     * @param file fichier source
     * @return objet lu
     * @throws IOException en cas d'erreur de lecture
     * @throws ClassNotFoundException si le type serialise est inconnu
     */
    public Object readRawFromFile(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return in.readObject();
        }
    }
}