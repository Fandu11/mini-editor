package com.model.form;

import java.awt.Color;
import java.awt.Polygon;
import java.awt.Shape;

/**
 * Forme polygonale reguliere.
 */
public class RegularPolygon extends AbstractForm {

    /** Nombre de cotes du polygone. */
    private int numberOfSides;
    /** Longueur d'un cote du polygone. */
    private int sideLength;

    /**
     * Cree une forme polygonale reguliere.
     *
     * @param x position x initiale
     * @param y position y initiale
     * @param color couleur initiale
     * @param centerRadius metadonnee de rayon central
     * @param translation metadonnee de translation
     */
    public RegularPolygon(int x, int y, Color color, int centerRadius, int translation) {
        super(x, y, color, centerRadius, translation);
        this.numberOfSides = 6;
        this.sideLength = 50;
    }

    /**
     * Construit la forme geometrique du polygone.
     *
     * @return polygone potentiellement pivote
     */
    @Override
    public Shape draw() {
        Polygon polygon = new Polygon();
        
        double angleStep = 2 * Math.PI / numberOfSides;
        
        for (int i = 0; i < numberOfSides; i++) {
            double angle = i * angleStep;
            int pointX = (int) (getPositionX() + sideLength * Math.cos(angle));
            int pointY = (int) (getPositionY() + sideLength * Math.sin(angle));
            polygon.addPoint(pointX, pointY);
        }

        return applyRotation(polygon, getPositionX(), getPositionY());
    }

    /**
     * @return nombre de cotes
     */
    public int getNumberOfSides() {
        return numberOfSides;
    }

    /**
     * Definit le nombre de cotes avec une borne minimale.
     *
     * @param numberOfSides nouveau nombre de cotes
     */
    public void setNumberOfSides(int numberOfSides) {
        this.numberOfSides = Math.max(3, numberOfSides);
        notifyObservers();
    }

    /**
     * @return longueur d'un cote
     */
    public int getSideLength() {
        return sideLength;
    }

    /**
     * Definit la longueur d'un cote avec une borne minimale.
     *
     * @param sideLength nouvelle longueur
     */
    public void setSideLength(int sideLength) {
        this.sideLength = Math.max(10, sideLength);
        notifyObservers();
    }
   
    /**
     * Cree une copie du polygone.
     *
     * @return polygone clone
     */
    @Override
    public Form cloneForm() {
        RegularPolygon clone = new RegularPolygon(getPositionX(), getPositionY(), getColor(), 0, 0);
        clone.setNumberOfSides(this.numberOfSides);
        clone.setSideLength(this.sideLength);
        clone.setRotationAngle(this.getRotationAngle());
        return clone;
    }
}
