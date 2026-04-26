package com.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;

import javax.swing.BorderFactory;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JMenuItem;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import com.model.WhiteboardData;
import com.controller.command.AddFormCommand;
import com.controller.command.CommandManager;
import com.controller.command.DeleteFormsCommand;
import com.controller.command.DeletePrototypeCommand;
import com.controller.command.EditFormCommand;
import com.controller.command.FormState;
import com.controller.command.FormStateUtil;
import com.controller.command.GroupCommand;
import com.controller.command.MoveSelectionToToolbarCommand;
import com.controller.command.MoveFormsCommand;
import com.controller.command.SelectionViewBridge;
import com.controller.command.UngroupCommand;
import com.model.form.Form;
import com.model.observer.Observer;
import com.model.form.AbstractForm;
import com.model.form.FormComposite;

/**
 * Panneau de canevas principal gerant le rendu, la selection et l'execution des commandes.
 */
public class WhiteboardPanel extends JPanel implements Observer, SelectionViewBridge {

    /** Modele central contenant etat et historique du tableau blanc. */
    private final WhiteboardData model;
    /** Vue locale des formes du modele pour simplifier l'utilisation interne. */
    private final List<Form> forms;
    /** Vue locale de la selection du modele pour simplifier l'utilisation interne. */
    private final List<Form> selectedForms;
    /** Vue locale du gestionnaire de commandes du modele. */
    private final CommandManager commandManager;

    /** Prototype en cours de glissement depuis la barre d'outils. */
    private Form draggedPrototype;
    /** Position courante du fantome de glisser-deposer. */
    private Point ghostPoint;
    /** Indique qu'un drag depuis la barre d'outils est actif. */
    private boolean draggingFromToolbar;

    /** Point de depart du deplacement de selection. */
    private Point dragStartPoint;
    /** Formes effectivement deplacees pendant le drag. */
    private final List<Form> dragMovedForms = new ArrayList<>();
    /** Positions initiales des formes deplacees. */
    private final List<Point> dragStartPositions = new ArrayList<>();
    /** Indique si un vrai deplacement a eu lieu. */
    private boolean hasDraggedSelection;

    /** Coin de depart du rectangle de selection. */
    private Point selectionStart;
    /** Coin courant du rectangle de selection. */
    private Point selectionCurrent;

    /** Reference vers la barre d'outils associee. */
    private Toolbar toolbarReference;
    /** Couche de superposition pour les apercus de drag. */
    private DragOverlayPanel dragOverlay;
    /** Menu contextuel du canevas. */
    private JPopupMenu contextMenu;

    /**
     * Cree le panneau de tableau blanc et associe les interactions souris/clavier.
     *
     * @param model donnees du whiteboard
     */
    public WhiteboardPanel(WhiteboardData model) {
        this.model = model;
        this.forms = model.getForms();
        this.selectedForms = model.getSelectedForms();
        this.commandManager = model.getCommandManager();

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        setFocusable(true);

        initContextMenu();
        initKeyBindings();
        
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (draggingFromToolbar) {
                    return;
                }
                
                if (SwingUtilities.isRightMouseButton(e)) {
                    showPopup(e);
                    return;
                }

                Form clicked = findTopFormAt(e.getPoint());

                if (clicked != null) {
                    if (e.isControlDown()) {
                        // Sélection multiple avec CTRL
                        if (selectedForms.contains(clicked)) selectedForms.remove(clicked);
                        else selectedForms.add(clicked);
                    } else {
                        // Sélection simple : on vide si on clique sur une nouvelle forme
                        if (!selectedForms.contains(clicked)) {
                            selectedForms.clear();
                            selectedForms.add(clicked);
                        }
                    }
                    dragStartPoint = e.getPoint();
                    startSelectionDragTracking();
                } else {
                    // On clique dans le vide : on commence un rectangle de sélection
                    selectedForms.clear();
                    selectionStart = e.getPoint();
                    selectionCurrent = e.getPoint();
                }
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!selectedForms.isEmpty() && dragStartPoint != null) {
                    // Déplacement de tous les objets sélectionnés
                    int dx = e.getX() - dragStartPoint.x;
                    int dy = e.getY() - dragStartPoint.y;
                    if (dx != 0 || dy != 0) {
                        hasDraggedSelection = true;
                    }
                    for (Form f : selectedForms) {
                        AbstractForm af = (AbstractForm) f;
                        af.setPositionX(af.getPositionX() + dx);
                        af.setPositionY(af.getPositionY() + dy);
                    }
                    dragStartPoint = e.getPoint();
                    updateSelectionDragOverlay();
                } else if (selectionStart != null) {
                    // Mise à jour du rectangle de sélection
                    selectionCurrent = e.getPoint();
                }
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                if (draggingFromToolbar) {
                    ghostPoint = e.getPoint();
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (selectionStart != null) {
                    // On finalise la sélection par rectangle
                    Rectangle bounds = getSelectionBounds();
                    for (Form f : forms) {
                        if (f.draw().getBounds2D().intersects(bounds)) {
                            if (!selectedForms.contains(f)) {
                                selectedForms.add(f);
                            }
                        }
                    }
                    selectionStart = null;
                    selectionCurrent = null;
                }
                if (draggingFromToolbar && ghostPoint != null && draggedPrototype != null) {
                    addFormAt(ghostPoint.x, ghostPoint.y);
                    clearDragState();
                }

                boolean droppedInTrash = false;
                boolean droppedInToolbar = false;

                boolean hasDraggedASelection =
                        !dragMovedForms.isEmpty() && !dragStartPositions.isEmpty();

                if (hasDraggedASelection) {
                    Point screenPoint = MouseInfo.getPointerInfo().getLocation();
                    if (toolbarReference != null && toolbarReference.isPointInTrash(screenPoint)) {
                        droppedInTrash = true;
                        restoreDraggedFormsToStartPositions();
                        executeDeleteSelection();
                    } else if (toolbarReference != null && toolbarReference.isPointInToolbar(screenPoint)) {
                        droppedInToolbar = true;
                        restoreDraggedFormsToStartPositions();
                        executeMoveSelectionToToolbar();
                    }
                }

                if (hasDraggedSelection && !droppedInTrash && !droppedInToolbar) {
                    recordMoveCommand();
                }

                clearSelectionDragTracking();
                clearDragOverlay();
                dragStartPoint = null;
                if (e.isPopupTrigger()) showPopup(e);
                repaint();
            }
        };

        addMouseMotionListener(mouseHandler);
        addMouseListener(mouseHandler);
    }

    private void initKeyBindings() {
        InputMap inputMap = getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actionMap = getActionMap();
        int menuShortcutKey = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        inputMap.put(KeyStroke.getKeyStroke("DELETE"), "deleteSelection");
        inputMap.put(KeyStroke.getKeyStroke("BACK_SPACE"), "deleteSelection");
        inputMap.put(KeyStroke.getKeyStroke('Z', menuShortcutKey), "undo");
        inputMap.put(KeyStroke.getKeyStroke('Y', menuShortcutKey), "redo");
        inputMap.put(KeyStroke.getKeyStroke('Z', menuShortcutKey | InputEvent.SHIFT_DOWN_MASK), "redo");

        actionMap.put("deleteSelection", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executeDeleteSelection();
            }
        });

        actionMap.put("undo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                undo();
            }
        });

        actionMap.put("redo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                redo();
            }
        });
    }

    /**
     * Demarre un glisser-deposer depuis la barre d'outils.
     *
     * @param prototype prototype en cours de glissement
     */
    public void startToolbarDrag(Form prototype) {
        this.draggedPrototype = prototype;
        this.draggingFromToolbar = true;
        this.ghostPoint = null;
        updateToolbarDragOverlay();
    }

    /**
     * Met a jour la position du fantome de drag depuis un point ecran.
     *
     * @param screenPoint point en coordonnees ecran
     */
    public void updateGhostLocation(Point screenPoint) {
        Point panelPoint = new Point(screenPoint);
        SwingUtilities.convertPointFromScreen(panelPoint, this);
        this.ghostPoint = panelPoint;
        updateToolbarDragOverlay();
        repaint();
    }

    /**
     * Annule un glisser-deposer en cours depuis la barre d'outils.
     */
    public void cancelToolbarDrag() {
        clearDragState();
        clearDragOverlay();
        repaint();
    }

    private void clearDragState() {
        draggedPrototype = null;
        ghostPoint = null;
        draggingFromToolbar = false;
    }

    /**
     * Definit le composant de superposition pour les apercus de drag.
     *
     * @param dragOverlay panneau de superposition
     */
    public void setDragOverlay(DragOverlayPanel dragOverlay) {
        this.dragOverlay = dragOverlay;
    }

    private void addFormAt(int x, int y) {
        if (draggedPrototype != null) {
            // Création du nouvel objet en copiant le prototype !
            Form newForm = draggedPrototype.cloneForm(); 

            // On centre la forme ou le groupe autour du point de dépôt.
            centerFormAt(newForm, x, y);

            if (newForm instanceof AbstractForm af) {
                af.addObserver(this);
            }
            
            commandManager.execute(new AddFormCommand(forms, newForm));
            repaint();
        }
    }

    /**
     * Dessine le contenu du canevas et les elements de selection.
     *
     * @param g contexte graphique
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dessin des formes
        for (Form form : forms) {
            drawForm(g2d, form);
        }

        // Dessin du rectangle de sélection (lasso)
        Rectangle sel = getSelectionBounds();
        if (sel != null) {
            g2d.setColor(new Color(0, 120, 215, 60)); // Bleu transparent
            g2d.fill(sel);
            g2d.setColor(new Color(0, 120, 215));
            g2d.draw(sel);
        }

        // Dessiner un contour autour des objets sélectionnés
        for (Form f : selectedForms) {
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 
                    10f, new float[]{5f}, 0f)); // Pointillé bleu
            g2d.draw(f.draw().getBounds2D());
        }

        // Dessin du ghost du drag and drop
        if (draggingFromToolbar && ghostPoint != null && draggedPrototype != null && (dragOverlay == null || !dragOverlay.hasPreview())) {
            Shape ghostShape = createGhostShape(ghostPoint.x, ghostPoint.y);
            if (ghostShape != null) {
                Color fill = draggedPrototype.getColor() != null ? draggedPrototype.getColor() : Color.GRAY;
                g2d.setColor(new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 120));
                g2d.fill(ghostShape);
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(1.2f));
                g2d.draw(ghostShape);
            }
        }
        
        g2d.dispose();
    }

    /**
     * Associe la barre d'outils au canevas.
     *
     * @param toolbar barre d'outils de l'application
     */
    public void setToolbar(Toolbar toolbar) {
        this.toolbarReference = toolbar;
    }

    /**
     * Verifie si un point ecran est dans la zone de suppression.
     *
     * @param screenPoint point en coordonnees ecran
     * @return {@code true} si le point est dans la corbeille
     */
    public boolean isPointInTrash(Point screenPoint) {
        return toolbarReference != null && toolbarReference.isPointInTrash(screenPoint);
    }

    /**
     * Execute la suppression d'un prototype depuis la barre d'outils.
     *
     * @param prototype prototype a supprimer
     */
    public void executeDeletePrototypeFromToolbar(Form prototype) {
        if (toolbarReference == null || prototype == null) {
            return;
        }

        commandManager.execute(
            new DeletePrototypeCommand(
                toolbarReference.getPrototypes(),
                prototype,
                toolbarReference::refreshAfterCommand
            )
        );
        repaint();
    }

    private void executeMoveSelectionToToolbar() {
        if (toolbarReference == null) {
            return;
        }

        if (selectedForms.isEmpty()) {
            return;
        }

        if (selectedForms.size() == 1) {
            commandManager.execute(
                new MoveSelectionToToolbarCommand(
                    toolbarReference.getPrototypes(),
                    selectedForms.get(0),
                    toolbarReference::refreshAfterCommand,
                    forms,
                    new ArrayList<>(selectedForms)
                )
            );
        } else if (selectedForms.size() > 1) {
            // Plusieurs formes : on crée un groupe cloné
            FormComposite groupPrototype = new FormComposite();
            for (Form form : selectedForms) {
                groupPrototype.add(form.cloneForm());
            }
            commandManager.execute(
                new MoveSelectionToToolbarCommand(
                    toolbarReference.getPrototypes(),
                    groupPrototype,
                    toolbarReference::refreshAfterCommand,
                    forms,
                    new ArrayList<>(selectedForms)
                )
            );
        }

        selectedForms.clear();
        dragStartPoint = null;
        selectionStart = null;
        selectionCurrent = null;
        clearSelectionDragTracking();
        repaint();
    }

    private void drawForm(Graphics2D g2d, Form form) {
        if (form instanceof FormComposite composite) {
            // Dessiner chaque enfant du groupe récursivement avec sa propre couleur
            for (Form child : composite.getChildren()) {
                drawForm(g2d, child);
            }
        } else {
            // Dessiner normalement une forme simple
            Shape shape = form.draw();
            Color color = form.getColor();
            if (color != null) {
                g2d.setColor(color);
            }
            g2d.fill(shape);
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.draw(shape);
        }
    }

    private Shape createGhostShape(int x, int y) {
        if (draggedPrototype != null) {
            Form ghost = draggedPrototype.cloneForm();
            centerFormAt(ghost, x, y);
            return ghost.draw();
        }
        return null;
    }

    private void centerFormAt(Form form, int centerX, int centerY) {
        if (!(form instanceof AbstractForm af)) {
            return;
        }

        Shape shape = form.draw();
        if (shape == null) {
            return;
        }

        Rectangle2D bounds = shape.getBounds2D();
        double deltaX = centerX - bounds.getCenterX();
        double deltaY = centerY - bounds.getCenterY();

        af.setPositionX((int) Math.round(af.getPositionX() + deltaX));
        af.setPositionY((int) Math.round(af.getPositionY() + deltaY));
    }

    private void updateToolbarDragOverlay() {
        if (dragOverlay == null || draggedPrototype == null || ghostPoint == null) {
            return;
        }

        Shape ghostShape = createGhostShape(ghostPoint.x, ghostPoint.y);
        if (ghostShape != null) {
            Color ghostColor = draggedPrototype.getColor() != null ? draggedPrototype.getColor() : Color.GRAY;
            Point overlayPoint = SwingUtilities.convertPoint(this, ghostPoint, dragOverlay);
            dragOverlay.showPreview(translateShapeTo(ghostShape, overlayPoint.x - ghostPoint.x, overlayPoint.y - ghostPoint.y), ghostColor);
        }
    }

    private void updateSelectionDragOverlay() {
        if (dragOverlay == null || selectedForms.isEmpty() || dragStartPoint == null) {
            return;
        }

        Area previewArea = new Area();
        Color previewColor = Color.BLUE;

        for (Form form : selectedForms) {
            Shape shape = form.draw();
            if (shape != null) {
                previewArea.add(new Area(shape));
                if (form.getColor() != null) {
                    previewColor = form.getColor();
                }
            }
        }

        Point overlayOrigin = SwingUtilities.convertPoint(this, new Point(0, 0), dragOverlay);
        dragOverlay.showPreview(
            translateShapeTo(previewArea, overlayOrigin.x, overlayOrigin.y),
            previewColor
        );
    }

    private void clearDragOverlay() {
        if (dragOverlay != null) {
            dragOverlay.clearPreview();
        }
    }

    private Shape translateShapeTo(Shape shape, int deltaX, int deltaY) {
        if (shape == null || (deltaX == 0 && deltaY == 0)) {
            return shape;
        }

        return java.awt.geom.AffineTransform.getTranslateInstance(deltaX, deltaY).createTransformedShape(shape);
    }

    private Form findTopFormAt(Point point) {
        for (int i = forms.size() - 1; i >= 0; i--) {
            Form form = forms.get(i);
            if (form.contains(point)) {
                return form;
            }
        }
        return null;
    }

    /**
     * Rafraichit l'affichage suite a une notification d'observateur.
     */
    @Override
    public void update () {
        repaint();
    }

    /**
     * Supprime la selection courante via une commande annulable.
     */
    public void executeDeleteSelection() {
        if (selectedForms.isEmpty()) {
            return;
        }

        commandManager.execute(new DeleteFormsCommand(forms, new ArrayList<>(selectedForms)));
        selectedForms.clear();
        dragStartPoint = null;
        selectionStart = null;
        selectionCurrent = null;
        clearSelectionDragTracking();
        repaint();
    }

    /**
     * Annule la derniere commande.
     */
    public void undo() {
        commandManager.undo();
        clearSelectionDragTracking();
        repaint();
    }

    /**
     * Retablit la derniere commande annulee.
     */
    public void redo() {
        commandManager.redo();
        clearSelectionDragTracking();
        repaint();
    }

    /**
     * Sauvegarde le contenu du canevas dans un fichier.
     *
     * @param file fichier de destination
     * @throws IOException en cas d'erreur d'ecriture
     */
    public void saveToFile(File file) throws IOException {
        model.saveToFile(file);
    }

    /**
     * Charge le contenu du canevas depuis un fichier.
     *
     * @param file fichier source
     * @throws IOException en cas d'erreur de lecture
     */
    public void loadFromFile(File file) throws IOException {
        model.loadFromFile(file);
        syncViewAfterModelLoad();
    }

    /**
     * Resynchronise l'etat d'interaction de la vue apres un chargement du modele.
     */
    public void syncViewAfterModelLoad() {
        clearSelectionDragTracking();
        clearDragState();
        clearDragOverlay();
        dragStartPoint = null;
        selectionStart = null;
        selectionCurrent = null;

        for (Form form : forms) {
            if (form instanceof AbstractForm af) {
                af.addObserver(this);
            }
        }
        repaint();
    }

    /**
     * Resynchronise l'etat d'interaction de la vue apres undo/redo cote modele.
     */
    public void syncViewAfterModelHistoryChange() {
        clearSelectionDragTracking();
        repaint();
    }

    private void startSelectionDragTracking() {
        dragMovedForms.clear();
        dragStartPositions.clear();
        hasDraggedSelection = false;

        for (Form f : selectedForms) {
            if (f instanceof AbstractForm af) {
                dragMovedForms.add(f);
                dragStartPositions.add(new Point(af.getPositionX(), af.getPositionY()));
            }
        }
    }

    private void clearSelectionDragTracking() {
        dragMovedForms.clear();
        dragStartPositions.clear();
        hasDraggedSelection = false;
    }

    private void restoreDraggedFormsToStartPositions() {
        if (dragMovedForms.isEmpty() || dragMovedForms.size() != dragStartPositions.size()) {
            return;
        }

        for (int i = 0; i < dragMovedForms.size(); i++) {
            Form f = dragMovedForms.get(i);
            if (f instanceof AbstractForm af) {
                Point start = dragStartPositions.get(i);
                af.setPositionX(start.x);
                af.setPositionY(start.y);
            }
        }
    }

    private void recordMoveCommand() {
        if (dragMovedForms.isEmpty() || dragMovedForms.size() != dragStartPositions.size()) {
            return;
        }

        List<Point> endPositions = new ArrayList<>(dragMovedForms.size());
        boolean changed = false;

        for (int i = 0; i < dragMovedForms.size(); i++) {
            Form f = dragMovedForms.get(i);
            if (!(f instanceof AbstractForm af)) {
                return;
            }

            Point end = new Point(af.getPositionX(), af.getPositionY());
            endPositions.add(end);

            if (!end.equals(dragStartPositions.get(i))) {
                changed = true;
            }
        }

        if (!changed) {
            return;
        }

        commandManager.recordExecuted(
            new MoveFormsCommand(dragMovedForms, dragStartPositions, endPositions)
        );
    }

    /**
     * Groupe la selection courante si elle contient au moins deux formes.
     */
    public void executeGroupSelection() {
        if (selectedForms.size() < 2) {
            return;
        }

        commandManager.execute(new GroupCommand(forms, selectedForms, this));
        clearSelectionDragTracking();
        repaint();
    }

    /**
     * Degroupe la selection si elle contient un seul groupe.
     */
    public void executeUngroupSelection() {
        if (selectedForms.size() != 1 || !(selectedForms.get(0) instanceof FormComposite group)) {
            return;
        }

        commandManager.execute(new UngroupCommand(forms, group, this));
        clearSelectionDragTracking();
        repaint();
    }

    /**
     * Ouvre la boite d'edition pour la forme selectionnee.
     */
    public void executeEditSelection() {
        if (selectedForms.size() != 1) {
            return;
        }

        Form target = selectedForms.get(0);
        FormState before = FormStateUtil.capture(target);
        FormState after = FormEditDialog.showEditDialogForState(this, target);

        // Pour un groupe, si la couleur n'a pas change, on neutralise la couleur
        // afin de preserver les couleurs individuelles des enfants.
        if (after != null && target instanceof FormComposite
            && Objects.equals(before.getColor(), after.getColor())) {
            before.setColor(null);
            after.setColor(null);
        }

        // Pour un groupe, ne pas reappliquer la taille si elle n'a pas ete modifiee.
        // Sinon une rotation seule peut declencher un redimensionnement involontaire.
        if (after != null && target instanceof FormComposite
            && Objects.equals(before.getWidth(), after.getWidth())
            && Objects.equals(before.getHeight(), after.getHeight())) {
            before.setWidth(null);
            before.setHeight(null);
            after.setWidth(null);
            after.setHeight(null);
        }

        if (after == null || before.equals(after)) {
            return;
        }

        commandManager.execute(new EditFormCommand(target, before, after));
        repaint();
    }

    // Backward-compatible API for existing callers.
    /**
     * Alias retrocompatible de {@link #executeGroupSelection()}.
     */
    public void groupSelectedForms() {
        executeGroupSelection();
    }

    /**
     * Alias retrocompatible de {@link #executeUngroupSelection()}.
     */
    public void ungroupSelectedForm() {
        executeUngroupSelection();
    }

    /**
     * Remplace la selection courante.
     *
     * @param newSelection nouvelle selection
     */
    public void replaceSelection(List<Form> newSelection) {
        selectedForms.clear();
        selectedForms.addAll(newSelection);
    }

    @Override
    public void repaintView() {
        repaint();
    }

    private Rectangle getSelectionBounds() {
        if (selectionStart == null || selectionCurrent == null) return null;
        return new Rectangle(
            Math.min(selectionStart.x, selectionCurrent.x),
            Math.min(selectionStart.y, selectionCurrent.y),
            Math.abs(selectionStart.x - selectionCurrent.x),
            Math.abs(selectionStart.y - selectionCurrent.y)
        );
    }

    private void initContextMenu() {
        contextMenu = new JPopupMenu();
        
        JMenuItem editItem = new JMenuItem("Éditer");
        editItem.addActionListener(e -> {
            if (!selectedForms.isEmpty()) {
                executeEditSelection();
            }
        });
        
        JMenuItem groupItem = new JMenuItem("Grouper");
        groupItem.addActionListener(e -> executeGroupSelection());
        
        JMenuItem ungroupItem = new JMenuItem("Dégrouper");
        ungroupItem.addActionListener(e -> executeUngroupSelection());

        contextMenu.add(editItem);
        contextMenu.add(groupItem);
        contextMenu.add(ungroupItem);
    }

    private void showPopup(MouseEvent e) {
        // On active/désactive les options selon le contexte
        boolean isSingleSelection = selectedForms.size() == 1;
        boolean isMultipleForms = selectedForms.size() > 1;
        boolean isSingleGroup = selectedForms.size() == 1 && selectedForms.get(0) instanceof FormComposite;
        
        contextMenu.getComponent(0).setEnabled(isSingleSelection); // Éditer - une forme simple ou un groupe
        contextMenu.getComponent(1).setEnabled(isMultipleForms); // Grouper - pour plusieurs formes
        contextMenu.getComponent(2).setEnabled(isSingleGroup); // Dégrouper - uniquement pour un groupe
        
        contextMenu.show(e.getComponent(), e.getX(), e.getY());
    }
}