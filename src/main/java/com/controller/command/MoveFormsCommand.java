package com.controller.command;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import com.model.form.AbstractForm;
import com.model.form.Form;

/**
 * Commande qui deplace plusieurs formes entre deux jeux de positions.
 */
public class MoveFormsCommand implements Command {

    private final List<Form> forms;
    private final List<Point> oldPositions;
    private final List<Point> newPositions;

    /**
     * Cree une commande de deplacement multiple.
     *
     * @param forms formes concernees
     * @param oldPositions positions initiales
     * @param newPositions positions finales
     */
    public MoveFormsCommand(List<Form> forms, List<Point> oldPositions, List<Point> newPositions) {
        this.forms = new ArrayList<>(forms);
        this.oldPositions = copyPoints(oldPositions);
        this.newPositions = copyPoints(newPositions);
    }

    /**
     * Applique les positions finales.
     */
    @Override
    public void execute() {
        applyPositions(newPositions);
    }

    /**
     * Restaure les positions initiales.
     */
    @Override
    public void undo() {
        applyPositions(oldPositions);
    }

    private void applyPositions(List<Point> positions) {
        for (int i = 0; i < forms.size(); i++) {
            if (forms.get(i) instanceof AbstractForm af) {
                Point p = positions.get(i);
                af.setPositionX(p.x);
                af.setPositionY(p.y);
            }
        }
    }

    private static List<Point> copyPoints(List<Point> points) {
        List<Point> copy = new ArrayList<>(points.size());
        for (Point p : points) {
            copy.add(new Point(p));
        }
        return copy;
    }
}
