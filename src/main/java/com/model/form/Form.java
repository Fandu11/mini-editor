package com.model.form;

import java.awt.Color;
import java.awt.Point;
import java.awt.Shape;
import java.io.Serializable;

/**
 * Contrat implemente par chaque forme dessinable dans l'editeur.
 */
public interface Form extends Serializable {

    /**
     * Construit la forme geometrique courante utilisee pour le rendu et le test de collision.
     *
     * @return la representation geometrique de cette forme
     */
    Shape draw();

    /**
     * Redimensionne la forme.
     */
    void resize();

    /**
     * Deplace la forme.
     */
    void move();

    /**
     * Fait pivoter la forme.
     */
    void rotate();

    /**
     * Retourne la couleur de remplissage courante.
     *
     * @return couleur courante
     */
    Color getColor();

    /**
     * Met a jour la couleur de remplissage.
     *
     * @param color nouvelle couleur
     */
    void setColor(Color color);

    /**
     * Retourne l'angle de rotation courant en degres.
     *
     * @return angle de rotation en degres
     */
    int getRotationAngle();

    /**
     * Definit l'angle de rotation en degres.
     *
     * @param angleDegrees angle de rotation en degres
     */
    void setRotationAngle(int angleDegrees);

    /**
     * Cree une copie profonde de la forme.
     *
     * @return forme clonee
     */
    Form cloneForm();

    /**
     * Verifie si un point est a l'interieur de la forme.
     *
     * @param point point a tester
     * @return {@code true} si le point est a l'interieur de la forme
     */
    default boolean contains(Point point) {
        Shape shape = draw();
        return shape != null && point != null && shape.contains(point);
    }
} 
