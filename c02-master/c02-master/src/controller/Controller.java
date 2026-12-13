package controller;

import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.LineClipper;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.Camera;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Mat4RotX;
import transforms.Mat4RotY;
import transforms.Mat4RotZ;
import transforms.Mat4Scale;
import transforms.Mat4Transl;
import transforms.Point2D;
import transforms.Point3D;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {


    //telesa ve scene
    private final Arrow arrow;
    private final Cube testCube;
    private final Tetrahedron tetrahedron;
    private final Cylinder cylinder;
    private final Sphere sphere;
    private final Pyramid pyramid;
    private final Cone cone;
    private final Torus torus;

    //poradi vlozeni
    private final Map<String, Solid> shapes = new LinkedHashMap<>();
    private Solid activeSolid;
    private double activeScale = 1.0;


    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;

    // krivky
    private final Curve fergusonCurve;
    private final Curve bezierCurve;
    private final Curve coonsCurve;

    //animace
    private final Timer animationTimer;

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        this.meshRenderer = new WireframeMeshRenderer(
            new GraphicsLineRasterizer(canvas.getRaster()),
            canvas.getRaster().getWidth(),
            canvas.getRaster().getHeight()
        );

        this.arrow = new Arrow();
        this.testCube = new Cube();
        this.tetrahedron = new Tetrahedron();
        this.cylinder = new Cylinder();
        this.sphere = new Sphere();
        this.pyramid = new Pyramid();
        this.cone = new Cone();
        this.torus = new Torus();

        //registrace teles do mapy, aby se dalo vybirat z menu
        shapes.put("Krychle", testCube);
        shapes.put("Tetraedr", tetrahedron);
        shapes.put("Válec", cylinder);
        shapes.put("Koule", sphere);
        shapes.put("Jehlan", pyramid);
        shapes.put("Kužel", cone);
        shapes.put("Torus", torus);
        for (String name : shapes.keySet()) {
            toolbar.registerShapeOption(name);
            toolbar.getShapeOptions().get(name).setSelected(true);
        }

        activeSolid = pyramid;
        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);
        resetInitialPositions();

        //vrcholy jehlanu jako ridici body pro krivky
        Point3D apex = pyramid.getVertexBuffer().get(4);
        Point3D base0 = pyramid.getVertexBuffer().get(0);
        Point3D base1 = pyramid.getVertexBuffer().get(1);
        Point3D base2 = pyramid.getVertexBuffer().get(2);
        Point3D base3 = pyramid.getVertexBuffer().get(3);

        this.fergusonCurve = new Curve(Cubic.FERGUSON, new Point3D[] {
            apex,
            base0,
            new Point3D(0.0, -0.75, 0.12, 0.0),
            new Point3D(0.55, 0.15, 0.12, 0.0)
        });
        this.bezierCurve = new Curve(Cubic.BEZIER, new Point3D[] {
            base1,
            new Point3D(-0.25, -0.75, 0.05),
            new Point3D(0.55, 0.25, 0.15),
            base3
        });
        this.coonsCurve = new Curve(Cubic.COONS, coonsControlPoints(base2, base0));
        this.animationTimer = new Timer(30, _ -> animateBodies());
    }

    public void init() {
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> render());
        toolbar.getArrowCheckBox().addActionListener(_ -> render());
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getAnimationCheckBox().addActionListener(_ -> {
            if (toolbar.getAnimationCheckBox().isSelected()) {
                animationTimer.start();
            } else {
                animationTimer.stop();
            }
        });

        for (String name : shapes.keySet()) {
            toolbar.getShapeOptions().get(name).addActionListener(_ -> render());
        }
        toolbar.getProjectionCheckBox().addActionListener(_ -> {
            boolean perspective = toolbar.getProjectionCheckBox().isSelected();
            if (perspective != cameraController.isPerspective()) {
                cameraController.toggleProjection();
            }
        });
    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
            toolbar.getShapesButton(), 0,
            toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {}

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private void registerResetShortcut() {
        // A window-level binding lets R reset the scene even when the canvas does not have focus.
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                //kamera ma prednost pred transformaci
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                    return;
                }
                handleSolidTransform(e);
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectSolidAt(e.getX(), e.getY());
                render();
                // vraceni fokusu platnu
                canvas.requestFocusInWindow();
            }
        });
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        // Draw the arrow only when its checkbox is selected.
        if (toolbar.getArrowCheckBox().isSelected()) {
            meshRenderer.renderTransformed(arrow, camera, projection, Color.white.getRGB());
        }

        for (Map.Entry<String, Solid> entry : shapes.entrySet()) {
            if (toolbar.getShapeOptions().get(entry.getKey()).isSelected()) {
                renderSolid(entry.getValue(), camera, projection);
            }
        }

        // krivky transformovany spolecne s jehlanem
        if (toolbar.getShapeOptions().get("Jehlan").isSelected()) {
            meshRenderer.renderTransformed(fergusonCurve, pyramid.getModelMatrix(), camera, projection, Color.cyan.getRGB());
            meshRenderer.renderTransformed(bezierCurve, pyramid.getModelMatrix(), camera, projection, Color.magenta.getRGB());
            meshRenderer.renderTransformed(coonsCurve, pyramid.getModelMatrix(), camera, projection, Color.orange.getRGB());
        }

        // Draw the X, Y, and Z axes only when selected; apply view and projection, but no object model transform.
        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
        }
        canvas.repaint();
    }

    //animace telesa - rotace kolem osy Y
    private void animateBodies() {
        Mat4 rotation = new Mat4RotY(Math.toRadians(2.0));
        for (Map.Entry<String, Solid> entry : shapes.entrySet()) {
            if (toolbar.getShapeOptions().get(entry.getKey()).isSelected()) {
                entry.getValue().applyModelTransform(rotation);
            }
        }
        render();
    }

    private void renderSolid(Solid solid, Camera camera, Mat4 projection) {
        //vybrane teleso zlute, ostatni bila
        int color = solid == activeSolid ? Color.yellow.getRGB() : Color.white.getRGB();
        meshRenderer.renderTransformed(solid, solid.getModelMatrix(), camera, projection, color);
    }

    //aplikace transformace na vybrane teleso
    private void handleSolidTransform(KeyEvent e) {
        if (activeSolid == null) {
            return;
        }

        Mat4 transform = null;
        double step = 0.08;
        double angle = Math.toRadians(5.0);
        switch (e.getKeyCode()) {
            case KeyEvent.VK_DOWN -> transform = new Mat4Transl(-step, 0.0, 0.0);
            case KeyEvent.VK_UP -> transform = new Mat4Transl(step, 0.0, 0.0);
            case KeyEvent.VK_LEFT -> transform = new Mat4Transl(0.0, step, 0.0);
            case KeyEvent.VK_RIGHT -> transform = new Mat4Transl(0.0, -step, 0.0);
            case KeyEvent.VK_PAGE_UP -> transform = new Mat4Transl(0.0, 0.0, step);
            case KeyEvent.VK_PAGE_DOWN -> transform = new Mat4Transl(0.0, 0.0, -step);
            case KeyEvent.VK_X -> transform = new Mat4RotX(e.isShiftDown() ? -angle : angle);
            case KeyEvent.VK_Y -> transform = new Mat4RotY(e.isShiftDown() ? -angle : angle);
            case KeyEvent.VK_Z -> transform = new Mat4RotZ(e.isShiftDown() ? -angle : angle);
            case KeyEvent.VK_ADD, KeyEvent.VK_EQUALS -> {
                activeScale = Math.min(activeScale * 1.1, 5.0);
                transform = new Mat4Scale(1.1);
            }
            case KeyEvent.VK_SUBTRACT, KeyEvent.VK_MINUS -> {
                activeScale = Math.max(activeScale * 0.9, 0.1);
                transform = new Mat4Scale(0.9);
            }
            default -> {
                return;
            }
        }
        activeSolid.applyModelTransform(transform);
        render();
    }

    private void selectSolidAt(int screenX, int screenY) {
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();
        Mat4 modelViewProjection = camera.getViewMatrix().mul(projection);
        double bestDistance = 12.0;
        Solid selected = null;

        for (Map.Entry<String, Solid> entry : shapes.entrySet()) {
            Solid solid = entry.getValue();
            if (!toolbar.getShapeOptions().get(entry.getKey()).isSelected()) {
                continue;
            }
            Mat4 transform = solid.getModelMatrix().mul(modelViewProjection);
            VertexIndexPair[] edges = getEdges(solid);
            for (VertexIndexPair edge : edges) {
                Point3D clipPoint1 = solid.getVertexBuffer().get(edge.first).mul(transform);
                Point3D clipPoint2 = solid.getVertexBuffer().get(edge.second).mul(transform);
                if (LineClipper.clip(clipPoint1, clipPoint2).isPresent()) {
                    Point2D p1 = toScreen(clipPoint1);
                    Point2D p2 = toScreen(clipPoint2);
                    double distance = distanceToSegment(screenX, screenY, p1.getX(), p1.getY(), p2.getX(), p2.getY());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        selected = solid;
                    }
                }
            }
        }
        if (selected != null) {
            activeSolid = selected;
            activeScale = 1.0;
        }
    }

    private static VertexIndexPair[] getEdges(Solid solid) {
        int size = solid.getIndexBuffer().size();
        VertexIndexPair[] edges = new VertexIndexPair[size / 2];
        for (int i = 0; i < size; i += 2) {
            edges[i / 2] = new VertexIndexPair(
                solid.getIndexBuffer().get(i),
                solid.getIndexBuffer().get(i + 1)
            );
        }
        return edges;
    }

    // prevede bod z clip space do pixelovych souradnic platna
    private Point2D toScreen(Point3D clipPoint) {
        java.util.Optional<transforms.Vec3D> dehomogenized = clipPoint.dehomog();
        if (dehomogenized.isEmpty()) {
            return new Point2D(-1000.0, -1000.0);
        }
        transforms.Vec3D point = dehomogenized.get();
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        return new Point2D(
            (point.getX() + 1.0) * (width - 1) / 2.0,
            (1.0 - point.getY()) * (height - 1) / 2.0
        );
    }

    //pocitani euklidovske vzdalenosti bodu od usecky(vyber telesa)
    private static double distanceToSegment(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0.0 && dy == 0.0) {
            return Math.hypot(px - x1, py - y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        t = Math.max(0.0, Math.min(1.0, t));
        double projectedX = x1 + t * dx;
        double projectedY = y1 + t * dy;
        return Math.hypot(px - projectedX, py - projectedY);
    }

    private void resetInitialPositions() {
        testCube.resetModelMatrix();
        testCube.applyModelTransform(new Mat4Transl(0.0, -1.0, 0.55));
        tetrahedron.resetModelMatrix();
        tetrahedron.applyModelTransform(new Mat4Transl(0.0, -1.0, -0.55));
        cylinder.resetModelMatrix();
        cylinder.applyModelTransform(new Mat4Transl(0.0, 0.0, -0.55));
        sphere.resetModelMatrix();
        sphere.applyModelTransform(new Mat4Transl(0.0, 1.0, -0.55));
        pyramid.resetModelMatrix();
        pyramid.applyModelTransform(new Mat4Transl(0.0, 0.0, 0.55));
        cone.resetModelMatrix();
        cone.applyModelTransform(new Mat4Transl(0.0, 1.0, 0.55));
        torus.resetModelMatrix();
        torus.applyModelTransform(new Mat4Transl(0.0, 0.0, 0.0));
        activeScale = 1.0;
    }

    private void resetScene() {
        animationTimer.stop();
        toolbar.getAnimationCheckBox().setSelected(false);
        toolbar.getAxesCheckBox().setSelected(false);
        toolbar.getArrowCheckBox().setSelected(true);
        for (String name : shapes.keySet()) {
            toolbar.getShapeOptions().get(name).setSelected(true);
        }
        toolbar.getProjectionCheckBox().setSelected(true);
        if (!cameraController.isPerspective()) {
            cameraController.toggleProjection();
        }
        resetInitialPositions();
        activeSolid = pyramid;
        cameraController.reset();
        render();
    }

    //krajni ridici body pro krivku Coonsovy interpolace -> spojita s jehlanem
    private static Point3D[] coonsControlPoints(Point3D start, Point3D end) {
        return new Point3D[] {
            new Point3D(
                2.0 * start.getX() - end.getX(),
                2.0 * start.getY() - end.getY(),
                0.40
            ),
            new Point3D(start.getX(), start.getY(), 0.40),
            new Point3D(end.getX(), end.getY(), 0.40),
            new Point3D(
                2.0 * end.getX() - start.getX(),
                2.0 * end.getY() - start.getY(),
                0.40
            )
        };
    }

    private record VertexIndexPair(int first, int second) {}

}
