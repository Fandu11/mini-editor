package com.model.form;

import java.awt.Color;
import java.awt.Shape;
import java.awt.Rectangle;

/**
 * Forme rectangulaire avec largeur et hauteur modifiables.
 */
public class RegularRectangle extends AbstractForm {

    /** Largeur du rectangle. */
    private int width;
    /** Hauteur du rectangle. */
    private int height;

    /**
     * Cree une forme rectangulaire.
     *
     * @param x position x initiale
     * @param y position y initiale
     * @param color couleur initiale
     * @param centerRadius metadonnee de rayon central
     * @param translation metadonnee de translation
     */
    public RegularRectangle(int x, int y, Color color, int centerRadius, int translation) {
        super(x, y, color, centerRadius, translation);
        this.width = 100;
        this.height = 80;
    }

    /**
     * Construit la forme geometrique du rectangle.
     *
     * @return rectangle potentiellement pivote
     */
    @Override
    public Shape draw() {
        Rectangle rectangle = new Rectangle(getPositionX(), getPositionY(), width, height);
        return applyRotation(
            rectangle,
            getPositionX() + (width / 2.0),
            getPositionY() + (height / 2.0)
        );
    }

    /**
     * @return largeur du rectangle
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return hauteur du rectangle
     */
    public int getHeight() {
        return height;
    }

    /**
     * Definit la largeur avec une borne minimale.
     *
     * @param width nouvelle largeur
     */
    public void setWidth(int width) {
        this.width = Math.max(10, width);
        notifyObservers();
    }

    /**
     * Definit la hauteur avec une borne minimale.
     *
     * @param height nouvelle hauteur
     */
    public void setHeight(int height) {
        this.height = Math.max(10, height);
        notifyObservers();
    }

    /**
     * Cree une copie du rectangle.
     *
     * @return rectangle clone
     */
    @Override
    public Form cloneForm() {
        RegularRectangle clone = new RegularRectangle(getPositionX(), getPositionY(), getColor(), 0, 0);
        clone.setWidth(this.width);
        clone.setHeight(this.height);
        clone.setRotationAngle(this.getRotationAngle());
        return clone;
    }
}
