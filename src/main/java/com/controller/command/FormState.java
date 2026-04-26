package com.controller.command;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Instantane des proprietes modifiables d'une forme.
 */
public class FormState {
    private int x;
    private int y;
    private int rotation;
    private Color color;

    private Integer width;
    private Integer height;

    private Integer sides;
    private Integer sideLength;
    private List<FormState> childStates;

    /**
     * @return position x
     */
    public int getX() {
        return x;
    }

    /**
     * @param x nouvelle position x
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * @return position y
     */
    public int getY() {
        return y;
    }

    /**
     * @param y nouvelle position y
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * @return angle de rotation
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * @param rotation nouvel angle de rotation
     */
    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    /**
     * @return couleur de la forme
     */
    public Color getColor() {
        return color;
    }

    /**
     * @param color nouvelle couleur
     */
    public void setColor(Color color) {
        this.color = color;
    }

    /**
     * @return largeur ou {@code null}
     */
    public Integer getWidth() {
        return width;
    }

    /**
     * @param defaultValue valeur de repli
     * @return largeur ou la valeur par defaut
     */
    public int getWidthOrDefault(int defaultValue) {
        return width != null ? width : defaultValue;
    }

    /**
     * @param width nouvelle largeur
     */
    public void setWidth(Integer width) {
        this.width = width;
    }

    /**
     * @return hauteur ou {@code null}
     */
    public Integer getHeight() {
        return height;
    }

    /**
     * @param defaultValue valeur de repli
     * @return hauteur ou la valeur par defaut
     */
    public int getHeightOrDefault(int defaultValue) {
        return height != null ? height : defaultValue;
    }

    /**
     * @param height nouvelle hauteur
     */
    public void setHeight(Integer height) {
        this.height = height;
    }

    /**
     * @return nombre de cotes ou {@code null}
     */
    public Integer getSides() {
        return sides;
    }

    /**
     * @param defaultValue valeur de repli
     * @return nombre de cotes ou la valeur par defaut
     */
    public int getSidesOrDefault(int defaultValue) {
        return sides != null ? sides : defaultValue;
    }

    /**
     * @param sides nouveau nombre de cotes
     */
    public void setSides(Integer sides) {
        this.sides = sides;
    }

    /**
     * @return longueur de cote ou {@code null}
     */
    public Integer getSideLength() {
        return sideLength;
    }

    /**
     * @param defaultValue valeur de repli
     * @return longueur de cote ou la valeur par defaut
     */
    public int getSideLengthOrDefault(int defaultValue) {
        return sideLength != null ? sideLength : defaultValue;
    }

    /**
     * @param sideLength nouvelle longueur de cote
     */
    public void setSideLength(Integer sideLength) {
        this.sideLength = sideLength;
    }

    /**
     * @return etats des enfants pour un groupe, ou {@code null}
     */
    public List<FormState> getChildStates() {
        return childStates;
    }

    /**
     * @param childStates etats des enfants d'un groupe
     */
    public void setChildStates(List<FormState> childStates) {
        this.childStates = childStates;
    }

    /**
     * Cree une copie complete de cet etat.
     *
     * @return copie de l'etat
     */
    public FormState copy() {
        FormState copy = new FormState();
        copy.x = x;
        copy.y = y;
        copy.rotation = rotation;
        copy.color = color;
        copy.width = width;
        copy.height = height;
        copy.sides = sides;
        copy.sideLength = sideLength;
        if (childStates != null) {
            List<FormState> childCopies = new ArrayList<>(childStates.size());
            for (FormState childState : childStates) {
                childCopies.add(childState.copy());
            }
            copy.childStates = childCopies;
        }
        return copy;
    }

    /**
     * Compare deux etats de forme.
     *
     * @param other objet compare
     * @return {@code true} si les etats sont egaux
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FormState state)) {
            return false;
        }

        return x == state.x
            && y == state.y
            && rotation == state.rotation
            && Objects.equals(color, state.color)
            && Objects.equals(width, state.width)
            && Objects.equals(height, state.height)
            && Objects.equals(sides, state.sides)
            && Objects.equals(sideLength, state.sideLength)
            && Objects.equals(childStates, state.childStates);
    }

    /**
     * @return code de hachage de l'etat
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y, rotation, color, width, height, sides, sideLength, childStates);
    }
}
