package com.controller.command;

import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;

import com.model.form.AbstractForm;
import com.model.form.Form;
import com.model.form.FormComposite;
import com.model.form.RegularPolygon;
import com.model.form.RegularRectangle;

/**
 * Methodes utilitaires pour capturer et appliquer {@link FormState}.
 */
public final class FormStateUtil {

    private FormStateUtil() {
    }

    /**
     * Capture l'etat courant d'une forme.
     *
     * @param form forme source
     * @return etat capture
     */
    public static FormState capture(Form form) {
        FormState state = new FormState();

        if (form instanceof AbstractForm abstractForm) {
            state.setX(abstractForm.getPositionX());
            state.setY(abstractForm.getPositionY());
        }

        state.setRotation(form.getRotationAngle());
        state.setColor(form.getColor());

        if (form instanceof RegularRectangle rectangle) {
            state.setWidth(rectangle.getWidth());
            state.setHeight(rectangle.getHeight());
        } else if (form instanceof RegularPolygon polygon) {
            state.setSides(polygon.getNumberOfSides());
            state.setSideLength(polygon.getSideLength());
        } else if (form instanceof FormComposite composite) {
            Shape boundsShape = composite.draw();
            if (boundsShape != null) {
                Rectangle bounds = boundsShape.getBounds();
                state.setWidth(bounds.width);
                state.setHeight(bounds.height);
            }

            List<FormState> childStates = new ArrayList<>();
            for (Form child : composite.getChildren()) {
                childStates.add(capture(child));
            }
            state.setChildStates(childStates);
        }

        return state;
    }

    /**
     * Applies a previously etat capture on a form.
     *
     * @param form forme cible
     * @param state etat a appliquer
     */
    public static void apply(Form form, FormState state) {
        if (form instanceof FormComposite composite && state.getChildStates() != null) {
            applyCompositeSnapshot(composite, state);
            return;
        }

        if (form instanceof AbstractForm abstractForm) {
            abstractForm.setPositionX(state.getX());
            abstractForm.setPositionY(state.getY());
        }

        form.setRotationAngle(state.getRotation());
        if (state.getColor() != null) {
            form.setColor(state.getColor());
        }

        if (form instanceof RegularRectangle rectangle) {
            if (state.getWidth() != null) {
                rectangle.setWidth(state.getWidth());
            }
            if (state.getHeight() != null) {
                rectangle.setHeight(state.getHeight());
            }
        } else if (form instanceof RegularPolygon polygon) {
            if (state.getSides() != null) {
                polygon.setNumberOfSides(state.getSides());
            }
            if (state.getSideLength() != null) {
                polygon.setSideLength(state.getSideLength());
            }
        } else if (form instanceof FormComposite composite) {
            if (state.getWidth() != null && state.getHeight() != null) {
                composite.resizeTo(state.getWidth(), state.getHeight());
            }
        }
    }

    private static void applyCompositeSnapshot(FormComposite composite, FormState state) {
        List<Form> children = composite.getChildren();
        List<FormState> childStates = state.getChildStates();

        int count = Math.min(children.size(), childStates.size());
        for (int i = 0; i < count; i++) {
            apply(children.get(i), childStates.get(i));
        }

        composite.setRotationStateFromSnapshot(state.getRotation());
    }
}
