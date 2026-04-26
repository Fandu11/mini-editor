package com.model.tool;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.model.form.Form;
import com.model.memento.FormListMemento;
import com.model.memento.FormListOriginator;

/**
 * Utilitaire de serialisation pour les formes du tableau blanc.
 */
public final class WhiteboardSaveLoad {

    private static final FormListPersistence CARETAKER = new FormListPersistence();

    private WhiteboardSaveLoad() {
    }

    /**
     * Sauvegarde des formes dans un fichier.
     *
     * @param file fichier de destination
     * @param forms formes a persister
     * @throws IOException si l'ecriture echoue ou que les arguments sont invalides
     */
    public static void save(File file, List<Form> forms) throws IOException {
        if (file == null) {
            throw new IOException("Aucun fichier de sauvegarde spécifié.");
        }

        FormListOriginator originator = new FormListOriginator();
        originator.setState(forms);
        CARETAKER.saveToFile(file, originator.saveToMemento());
    }

    /**
     * Charge des formes depuis un fichier.
     *
     * @param file fichier source
     * @return formes deserialisees
     * @throws IOException si le fichier est invalide ou ne peut pas etre lu
     */
    public static List<Form> load(File file) throws IOException {
        if (file == null) {
            throw new IOException("Aucun fichier de chargement spécifié.");
        }

        Object raw;
        try {
            raw = CARETAKER.readRawFromFile(file);
        } catch (ClassNotFoundException e) {
            throw new IOException("Format de sauvegarde invalide.", e);
        }

        // Format actuel: memento. Format historique: List<Form>.
        if (raw instanceof FormListMemento memento) {
            FormListOriginator originator = new FormListOriginator();
            originator.restoreFromMemento(memento);
            return originator.getState();
        }

        if (!(raw instanceof List<?> rawList)) {
            throw new IOException("Fichier de sauvegarde invalide.");
        }

        List<Form> forms = new ArrayList<>();
        for (Object element : rawList) {
            if (!(element instanceof Form form)) {
                throw new IOException("Fichier de sauvegarde invalide.");
            }
            forms.add(form);
        }

        return forms;
    }
}