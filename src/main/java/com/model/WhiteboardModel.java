package com.model;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.controller.command.CommandManager;
import com.model.form.AbstractForm;
import com.model.form.Form;
import com.model.form.RegularPolygon;
import com.model.form.RegularRectangle;
import com.model.tool.ToolbarSaveLoad;
import com.model.tool.WhiteboardSaveLoad;

/**
 * Modele central du tableau blanc: etat des formes, selection et historique des commandes.
 * Singleton qui assure une unique instance du modele pendant l'execution.
 */
public class WhiteboardModel implements WhiteboardData, ToolbarData {

    private static final WhiteboardModel INSTANCE = new WhiteboardModel();

    private final List<Form> forms = new ArrayList<>();
    private final List<Form> selectedForms = new ArrayList<>();
    private final CommandManager commandManager = new CommandManager();
    private final List<Form> prototypes = new ArrayList<>();

    /**
     * Constructeur prive pour enforcer le pattern singleton.
     */
    private WhiteboardModel() {
    }

    /**
     * @return instance unique du modele
     */
    public static WhiteboardModel getInstance() {
        return INSTANCE;
    }

    /**
     * @return liste des formes presentes sur le canevas
     */
    public List<Form> getForms() {
        return forms;
    }

    /**
     * @return liste des formes actuellement selectionnees
     */
    public List<Form> getSelectedForms() {
        return selectedForms;
    }

    /**
     * @return liste des prototypes de la barre d'outils
     */
    public List<Form> getPrototypes() {
        return prototypes;
    }

    /**
     * @return gestionnaire de commandes annulation/retablissement
     */
    public CommandManager getCommandManager() {
        return commandManager;
    }

    /**
     * Sauvegarde les formes du modele dans un fichier.
     *
     * @param file fichier cible
     * @throws IOException en cas d'erreur d'ecriture
     */
    public void saveToFile(File file) throws IOException {
        WhiteboardSaveLoad.save(file, forms);
    }

    /**
     * Charge les formes depuis un fichier et reinitialise selection/historique.
     *
     * @param file fichier source
     * @throws IOException en cas d'erreur de lecture
     */
    public void loadFromFile(File file) throws IOException {
        List<Form> loadedForms = WhiteboardSaveLoad.load(file);
        forms.clear();
        forms.addAll(loadedForms);
        selectedForms.clear();
        commandManager.clearHistory();
    }

    /**
     * Initialise les prototypes par defaut et les charge s'ils existent.
     */
    public void initializePrototypes() {
        prototypes.clear();
        prototypes.addAll(loadPrototypesFromPersistence());
        ensureDefaultPrototypesFirst();
    }

    /**
     * Garantit que rectangle puis polygone sont en tete de la liste de prototypes.
     */
    public void ensureDefaultPrototypesFirst() {
        Form firstRectangle = null;
        Form firstPolygon = null;
        List<Form> remaining = new ArrayList<>();

        for (Form form : prototypes) {
            if (firstRectangle == null && form instanceof RegularRectangle) {
                firstRectangle = form;
            } else if (firstPolygon == null && form instanceof RegularPolygon) {
                firstPolygon = form;
            } else {
                remaining.add(form);
            }
        }

        if (firstRectangle == null) {
            firstRectangle = createDefaultRectangle();
        }
        if (firstPolygon == null) {
            firstPolygon = createDefaultPolygon();
        }

        prototypes.clear();
        prototypes.add(firstRectangle);
        prototypes.add(firstPolygon);
        prototypes.addAll(remaining);
    }

    /**
     * Persiste les prototypes courants.
     */
    public void savePrototypes() {
        ToolbarSaveLoad.saveDefault(prototypes);
    }

    private List<Form> loadPrototypesFromPersistence() {
        List<Form> loaded = ToolbarSaveLoad.loadDefault();
        List<Form> normalized = new ArrayList<>();

        for (Form form : loaded) {
            Form clone = form.cloneForm();
            if (clone instanceof AbstractForm af) {
                af.setPositionX(0);
                af.setPositionY(0);
            }
            normalized.add(clone);
        }

        return normalized;
    }

    private Form createDefaultRectangle() {
        return new RegularRectangle(0, 0, java.awt.Color.BLUE, 0, 0);
    }

    private Form createDefaultPolygon() {
        return new RegularPolygon(0, 0, java.awt.Color.RED, 0, 0);
    }
}
