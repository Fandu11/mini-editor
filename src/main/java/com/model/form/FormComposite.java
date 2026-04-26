package com.model.form;

import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import com.model.observer.Observer;

/**
 * Forme composite qui regroupe plusieurs formes enfants.
 */
public class FormComposite extends AbstractForm {

    /** Formes enfants contenues dans le groupe. */
    private final List<Form> children = new ArrayList<>();

    /**
     * Cree un groupe vide.
     */
    public FormComposite() {
        // Un groupe n'a pas de position propre au départ, elle dépend de ses enfants
        super(0, 0, null, 0, 0);
    }

    /**
     * Ajoute une forme enfant au groupe.
     *
     * @param form forme a ajouter
     */
    public void add(Form form) {
        children.add(form);
        // Le groupe adopte la couleur du premier enfant
        if (children.size() == 1 && form.getColor() != null) {
            super.setColor(form.getColor());
        }
        notifyObservers();
    }

    /**
     * Retire une forme enfant du groupe.
     *
     * @param form forme a retirer
     */
    public void remove(Form form) {
        children.remove(form);
        notifyObservers();
    }

    /**
     * @return liste des formes enfants
     */
    public List<Form> getChildren() {
        return children;
    }

    /**
     * Construit la surface composee de tous les enfants.
     *
     * @return aire composee du groupe
     */
    @Override
    public Shape draw() {
        // On combine les formes de tous les enfants pour le rendu et la détection de clic
        Area groupArea = new Area();
        for (Form child : children) {
            Shape childShape = child.draw();
            if (childShape != null) {
                groupArea.add(new Area(childShape));
            }
        }
        return groupArea;
    }

    /**
     * Propage la couleur a tous les enfants du groupe.
     *
     * @param color nouvelle couleur
     */
    @Override
    public void setColor(Color color) {
        // Propagation récursive du changement de couleur à tous les membres du groupe
        for (Form child : children) {
            child.setColor(color);
        }
        notifyObservers();
    }

    /**
     * Applique une rotation de groupe en faisant tourner chaque enfant autour du centre du groupe.
     *
     * @param angleDegrees angle absolu du groupe
     */
    @Override
    public void setRotationAngle(int angleDegrees) {
        int normalized = ((angleDegrees % 360) + 360) % 360;
        int current = getRotationAngle();
        int delta = normalized - current;

        if (delta == 0 || children.isEmpty()) {
            super.setRotationAngle(normalized);
            return;
        }

        Rectangle2D bounds = getGroupBounds();
        if (bounds == null) {
            super.setRotationAngle(normalized);
            return;
        }

        double centerX = bounds.getCenterX();
        double centerY = bounds.getCenterY();
        double radians = Math.toRadians(delta);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        for (Form child : children) {
            rotateRecursively(child, delta, centerX, centerY, cos, sin);
        }

        super.setRotationAngle(normalized);
        notifyObservers();
    }

    /**
     * Redimensionne le groupe en appliquant un facteur de scale aux enfants autour du centre du groupe.
     *
     * @param targetWidth largeur cible du bounding box du groupe
     * @param targetHeight hauteur cible du bounding box du groupe
     */
    public void resizeTo(int targetWidth, int targetHeight) {
        Rectangle2D bounds = getGroupBounds();
        if (bounds == null) {
            return;
        }

        double currentWidth = Math.max(1.0, bounds.getWidth());
        double currentHeight = Math.max(1.0, bounds.getHeight());

        double scaleX = Math.max(0.05, targetWidth / currentWidth);
        double scaleY = Math.max(0.05, targetHeight / currentHeight);

        scaleChildren(scaleX, scaleY, bounds.getCenterX(), bounds.getCenterY());
        notifyObservers();
    }

    /**
     * Deplace le groupe en x et applique le delta a ses enfants.
     *
     * @param x nouvelle position x du groupe
     */
    @Override
    public void setPositionX(int x) {
        int delta = x - getPositionX();
        super.setPositionX(x);
        for (Form child : children) {
            if (child instanceof AbstractForm af) {
                af.setPositionX(af.getPositionX() + delta);
            }
        }
    }

    /**
     * Deplace le groupe en y et applique le delta a ses enfants.
     *
     * @param y nouvelle position y du groupe
     */
    @Override
    public void setPositionY(int y) {
        int delta = y - getPositionY();
        super.setPositionY(y);
        for (Form child : children) {
            if (child instanceof AbstractForm af) {
                af.setPositionY(af.getPositionY() + delta);
            }
        }
    }

    /**
     * Enregistre un observateur sur le groupe et ses enfants.
     *
     * @param o observateur a enregistrer
     */
    @Override
    public void addObserver(Observer o) {
        super.addObserver(o);
        for (Form child : children) {
            if (child instanceof AbstractForm af) {
                af.addObserver(o);
            }
        }
    }

    /**
     * Cree une copie profonde du groupe et de ses enfants.
     *
     * @return copie du groupe
     */
    @Override
    public Form cloneForm() {
        FormComposite clone = new FormComposite();
        clone.setPositionX(this.getPositionX());
        clone.setPositionY(this.getPositionY());
        for (Form child : this.getChildren()) {
            clone.add(child.cloneForm()); 
        }
        return clone;
    }

    private void scaleChildren(double scaleX, double scaleY, double centerX, double centerY) {
        for (Form child : children) {
            scaleRecursively(child, scaleX, scaleY, centerX, centerY);
        }
    }

    private void scaleRecursively(Form form, double scaleX, double scaleY, double centerX, double centerY) {
        if (form instanceof FormComposite composite) {
            for (Form nestedChild : composite.children) {
                scaleRecursively(nestedChild, scaleX, scaleY, centerX, centerY);
            }
            return;
        }

        if (form instanceof AbstractForm af) {
            double relX = af.getPositionX() - centerX;
            double relY = af.getPositionY() - centerY;

            int newX = (int) Math.round(centerX + (relX * scaleX));
            int newY = (int) Math.round(centerY + (relY * scaleY));

            af.setPositionX(newX);
            af.setPositionY(newY);
        }

        if (form instanceof RegularRectangle rectangle) {
            rectangle.setWidth((int) Math.round(rectangle.getWidth() * scaleX));
            rectangle.setHeight((int) Math.round(rectangle.getHeight() * scaleY));
        } else if (form instanceof RegularPolygon polygon) {
            double meanScale = (scaleX + scaleY) / 2.0;
            polygon.setSideLength((int) Math.round(polygon.getSideLength() * meanScale));
        }
    }

    private void rotateRecursively(
        Form form,
        int delta,
        double centerX,
        double centerY,
        double cos,
        double sin
    ) {
        if (form instanceof FormComposite composite) {
            // Synchronise l'angle logique du sous-groupe sans reappliquer une rotation complete.
            composite.setRotationState(composite.getRotationAngle() + delta);
            for (Form nestedChild : composite.children) {
                rotateRecursively(nestedChild, delta, centerX, centerY, cos, sin);
            }
            return;
        }

        if (form instanceof AbstractForm af) {
            if (form instanceof RegularRectangle rectangle) {
                double rectCenterX = af.getPositionX() + (rectangle.getWidth() / 2.0);
                double rectCenterY = af.getPositionY() + (rectangle.getHeight() / 2.0);

                double relX = rectCenterX - centerX;
                double relY = rectCenterY - centerY;

                int newCenterX = (int) Math.round(centerX + (relX * cos) - (relY * sin));
                int newCenterY = (int) Math.round(centerY + (relX * sin) + (relY * cos));

                af.setPositionX((int) Math.round(newCenterX - (rectangle.getWidth() / 2.0)));
                af.setPositionY((int) Math.round(newCenterY - (rectangle.getHeight() / 2.0)));
            } else {
                double relX = af.getPositionX() - centerX;
                double relY = af.getPositionY() - centerY;

                int newX = (int) Math.round(centerX + (relX * cos) - (relY * sin));
                int newY = (int) Math.round(centerY + (relX * sin) + (relY * cos));

                af.setPositionX(newX);
                af.setPositionY(newY);
            }
        }

        form.setRotationAngle(form.getRotationAngle() + delta);
    }

    private void setRotationState(int angleDegrees) {
        super.setRotationAngle(angleDegrees);
    }

    /**
     * Restaure uniquement l'etat d'angle logique du groupe sans reappliquer de transformation geometrique.
     *
     * @param angleDegrees angle a restaurer
     */
    public void setRotationStateFromSnapshot(int angleDegrees) {
        setRotationState(angleDegrees);
    }

    private Rectangle2D getGroupBounds() {
        Shape shape = draw();
        if (shape == null) {
            return null;
        }
        Rectangle2D bounds = shape.getBounds2D();
        if (bounds.isEmpty()) {
            return null;
        }
        return bounds;
    }
}
