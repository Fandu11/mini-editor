package com.view;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Component;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import com.controller.command.FormState;
import com.controller.command.FormStateUtil;
import com.model.form.Form;
import com.model.form.FormComposite;
import com.model.form.RegularRectangle;
import com.model.form.RegularPolygon;

/**
 * Boite de dialogue d'edition des proprietes d'une forme (couleur, rotation, taille).
 * Encapsule toute la logique UI de modification.
 */
public class FormEditDialog {

    /**
     * Ouvre la boite de dialogue d'edition et retourne l'etat mis a jour sans l'appliquer.
     *
     * @param parentComponent composant UI parent
     * @param form forme a modifier
     * @return etat mis a jour, ou {@code null} en cas d'annulation
     */
    public static FormState showEditDialogForState(Object parentComponent, Form form) {
        FormState initialState = FormStateUtil.capture(form);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Rotation (deg):"));
        JSpinner rotationSpinner = new JSpinner(
            new SpinnerNumberModel(initialState.getRotation(), 0, 359, 1)
        );
        panel.add(rotationSpinner);

        final Color[] selectedColor = new Color[] { initialState.getColor() };
        panel.add(new JLabel("Couleur:"));
        JButton colorButton = new JButton("Choisir...");
        colorButton.setBackground(selectedColor[0]);
        colorButton.setForeground(Color.BLACK);
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(
                (Component) parentComponent,
                "Choisir une couleur",
                selectedColor[0]
            );
            if (chosen != null) {
                selectedColor[0] = chosen;
                colorButton.setBackground(chosen);
            }
        });
        panel.add(colorButton);

        JSpinner widthSpinner = null;
        JSpinner heightSpinner = null;
        JSpinner sidesSpinner = null;
        JSpinner sideLengthSpinner = null;

        if (form instanceof RegularRectangle || form instanceof FormComposite) {
            panel.add(new JLabel("Largeur:"));
            widthSpinner = new JSpinner(
                new SpinnerNumberModel(initialState.getWidthOrDefault(100), 10, 1000, 5)
            );
            panel.add(widthSpinner);

            panel.add(new JLabel("Hauteur:"));
            heightSpinner = new JSpinner(
                new SpinnerNumberModel(initialState.getHeightOrDefault(80), 10, 1000, 5)
            );
            panel.add(heightSpinner);
        } else if (form instanceof RegularPolygon) {
            panel.add(new JLabel("Nombre de cotes:"));
            sidesSpinner = new JSpinner(
                new SpinnerNumberModel(initialState.getSidesOrDefault(6), 3, 20, 1)
            );
            panel.add(sidesSpinner);

            panel.add(new JLabel("Longueur d'un cote:"));
            sideLengthSpinner = new JSpinner(
                new SpinnerNumberModel(initialState.getSideLengthOrDefault(50), 10, 600, 5)
            );
            panel.add(sideLengthSpinner);
        }

        int result = JOptionPane.showConfirmDialog(
            (Component) parentComponent,
            panel,
            "Modifier la forme",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        FormState updatedState = initialState.copy();
        updatedState.setColor(selectedColor[0]);
        updatedState.setRotation((Integer) rotationSpinner.getValue());

        if (form instanceof FormComposite) {
            updatedState.setChildStates(null);
        }

        if (widthSpinner != null && heightSpinner != null) {
            updatedState.setWidth((Integer) widthSpinner.getValue());
            updatedState.setHeight((Integer) heightSpinner.getValue());
        }

        if (sidesSpinner != null && sideLengthSpinner != null) {
            updatedState.setSides((Integer) sidesSpinner.getValue());
            updatedState.setSideLength((Integer) sideLengthSpinner.getValue());
        }

        return updatedState;
    }

    /**
     * Ouvre une boite de dialogue d'edition et applique les changements si OK est clique.
     *
     * @param parentComponent composant auquel rattacher la boite de dialogue
     * @param form forme a modifier
     * @return {@code true} si des changements ont ete appliques, sinon {@code false}
     */
    public static boolean showEditDialog(Object parentComponent, Form form) {
        FormState state = showEditDialogForState(parentComponent, form);
        if (state == null) {
            return false;
        }

        FormStateUtil.apply(form, state);

        return true;
    }
}
