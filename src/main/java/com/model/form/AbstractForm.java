package com.model.form;

import java.awt.geom.AffineTransform;

import com.model.observer.Observable;

import java.awt.Color;
import java.awt.Shape;

/**
 * Implementation de base partagee par les formes de l'editeur.
 */
public abstract class AbstractForm extends Observable implements Form{

    /** Position x de la forme. */
    private int positionX;
    /** Position y de la forme. */
    private int positionY;

    /** Couleur de remplissage de la forme. */
    private Color color;

    /** Rayon central optionnel conserve pour compatibilite. */
    @SuppressWarnings("unused")
    private int centerRadius;
    /** Angle de rotation courant en degres. */
    private int rotationAngle;

    /** Translation optionnelle conservee pour compatibilite. */
    @SuppressWarnings("unused")
    private int translation;

    /**
     * Construit une forme de base.
     *
     * @param x coordonnee x
     * @param y coordonnee y
     * @param color couleur initiale
     * @param centerRadius metadonnee de rayon central
     * @param translation metadonnee de translation
     */
    public AbstractForm(int x, int y, Color color, int centerRadius, int translation) {
        this.positionX = x;
        this.positionY = y;

        this.color = color;

        this.centerRadius = centerRadius;
        this.rotationAngle = 0;

        this.translation = translation;
    }

    /**
     * Methode de dessin par defaut.
     *
     * @return {@code null} dans l'implementation de base
     */
    @Override
    public Shape draw() {
        System.out.println("Drawing form");
        return null;
    }

    /**
     * Implementation de redimensionnement par defaut.
     */
    @Override
    public void resize() {
        System.out.println("Resizing form");
    }

    /**
     * Implementation de deplacement par defaut.
     */
    @Override
    public void move() {
        System.out.println("Moving form");
    }

    /**
     * Applique une rotation incrementale de 15 degres.
     */
    @Override
    public void rotate() {
        setRotationAngle(rotationAngle + 15);
    }

    /**
     * @return couleur courante
     */
    @Override
    public Color getColor() {
        return color;
    }

    /**
     * Met a jour la couleur puis notifie les observateurs.
     *
     * @param color nouvelle couleur
     */
    @Override
    public void setColor(Color color) {
        if (color != null) {
            this.color = color;
            notifyObservers();
        }
    }

    /**
     * @return angle de rotation courant
     */
    @Override
    public int getRotationAngle() {
        return rotationAngle;
    }

    /**
     * Definit l'angle de rotation puis notifie les observateurs.
     *
     * @param angleDegrees angle en degres
     */
    @Override
    public void setRotationAngle(int angleDegrees) {
        this.rotationAngle = ((angleDegrees % 360) + 360) % 360;
        notifyObservers();
    }

    /**
     * Applique la rotation courante autour du pivot fourni.
     *
     * @param baseShape forme source
     * @param pivotX pivot de rotation x
     * @param pivotY pivot de rotation y
      * @return forme pivotee, ou forme source si aucune rotation n'est necessaire
     */
    protected Shape applyRotation(Shape baseShape, double pivotX, double pivotY) {
        if (baseShape == null || rotationAngle == 0) {
            return baseShape;
        }
        AffineTransform transform = AffineTransform.getRotateInstance(
            Math.toRadians(rotationAngle),
            pivotX,
            pivotY
        );
        return transform.createTransformedShape(baseShape);
    }

    /**
     * @return position x courante
     */
    public int getPositionX() {
        return positionX;
    }

    /**
     * @return position y courante
     */
    public int getPositionY() {
        return positionY;
    }

    /**
     * Met a jour la position x et notifie les observateurs.
     *
     * @param x nouvelle position x
     */
    public void setPositionX(int x) {
        this.positionX = x;
        notifyObservers();
    }

    /**
     * Met a jour la position y et notifie les observateurs.
     *
     * @param y nouvelle position y
     */
    public void setPositionY(int y) {
        this.positionY = y;
        notifyObservers();
    }
    
}
