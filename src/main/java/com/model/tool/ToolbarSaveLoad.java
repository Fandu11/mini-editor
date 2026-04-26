package com.model.tool;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.model.form.Form;

/**
 * Utilitaire de persistance pour les prototypes de la barre d'outils.
 */
public final class ToolbarSaveLoad {

    private static final String SAVE_FILE_NAME = ".micro-editeur-toolbar.medit";

    private ToolbarSaveLoad() {
    }

    /**
     * Charge les prototypes par defaut depuis le fichier de sauvegarde du dossier utilisateur.
     *
     * @return prototypes charges, ou liste vide en cas d'echec
     */
    public static List<Form> loadDefault() {
        File file = getDefaultSaveFile();
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try {
            return WhiteboardSaveLoad.load(file);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    /**
     * Sauvegarde les prototypes courants dans le fichier de sauvegarde du dossier utilisateur.
     *
     * @param forms prototypes a sauvegarder
     */
    public static void saveDefault(List<Form> forms) {
        try {
            WhiteboardSaveLoad.save(getDefaultSaveFile(), forms);
        } catch (IOException e) {
            // Ne pas bloquer l'UI si l'écriture échoue.
        }
    }

    private static File getDefaultSaveFile() {
        String userHome = System.getProperty("user.home", ".");
        return new File(userHome, SAVE_FILE_NAME);
    }
}