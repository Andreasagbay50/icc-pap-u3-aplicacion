import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public class Ventana extends JFrame {

    private final Pista pista;
    private final JPanel lienzo;

    private final JLabel estado;
    private static final int IZQ = 65;
    private static final int ALTO = 55;
    private Point mouse;
    private final Map<String, Salto> saltos = new HashMap<>();

    private static class Salto {
        double offsetY;
        double velocidadY;
    }

    public Ventana(Pista pista) {
        super("Carrera de Hilos");
        this.pista = pista;
        estado = new JLabel();
        lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }

        };

        lienzo.setBackground(Color.WHITE);
        lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, 300));
        add(new JScrollPane(lienzo), BorderLayout.CENTER);
        lienzo.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
            }

        });
        lienzo.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                saltarConClick(e.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
                pista.acelerar(null);
            }
        });

        JPanel controles = new JPanel();
        for (String name : new String[] { "A", "B" }) {
            JButton btnClonar = new JButton("Clonar " + name);
            btnClonar.setFocusable(false);
            btnClonar.addActionListener(e -> {
                pista.clonar(name);
            });
            controles.add(btnClonar);
        }

        controles.add(estado);
        // Frame -> controles
        add(controles, BorderLayout.SOUTH);

        Timer refresco = new Timer(30, null);
        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            if (!pista.pausada()) {
                actualizarSaltos();
                actualizarMouse(vista);
            }
            int altura = Math.max(300, 45 + vista.corredores().size() * ALTO);

            if (lienzo.getPreferredSize().height != altura) {
                lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, altura));
                lienzo.revalidate();
            }
            lienzo.repaint();

            if (vista.ganador() != null) {
                estado.setText("Ganador : " + vista.ganador());
                refresco.stop();
            }

        });
        refresco.start();
        JButton btnReiniciar = new JButton();
        btnReiniciar.setFocusable(false);
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            saltos.clear();
            estado.setText("EN CARRERA");
            refresco.restart();
            lienzo.repaint();

        });
        controles.add(btnReiniciar);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "pausarCarrera");
        getRootPane().getActionMap().put("pausarCarrera", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (pista.vista().ganador() != null) {
                    return;
                }
                boolean pausada = pista.alternarPausa();
                estado.setText(pausada ? "PAUSADO" : "EN CARRERA");
                lienzo.repaint();
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

    }

    private Polygon crearCohete(int x, int y) {
        int[] xs = { x + 5, x + 1, x + 11, x + 18, x + Pista.LADO, x + 18, x + 11, x + 1, x + 5 };
        int[] ys = { y + 10, y + 2, y + 8, y + 8, y + 14, y + 20, y + 20, y + 26, y + 18 };
        return new Polygon(xs, ys, xs.length);
    }

    private void dibujar(Graphics g, Pista.Vista vista) {
        int metaX = IZQ + pista.meta();

        g.setColor(Color.BLACK);
        g.drawString("META", metaX - 15, 18);
        if (pista.pausada()) {
            g.setColor(Color.RED);
            g.drawString("PAUSADO", 8, 18);
        }
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());

        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y + 19);

            g.setColor(Color.DARK_GRAY);
            g.drawLine(IZQ, y + 35, metaX, y + 35);

            int px = IZQ + c.x();
            int py = y + offsetSalto(c.nombre());

            // Cuerpo del cohete
            g.setColor(c.color());
            g.fillPolygon(crearCohete(px, py));

            y += ALTO;

        }
    }

    private void saltarConClick(Point click) {
        Pista.Vista vista = pista.vista();
        if (vista.ganador() != null || pista.pausada()) {
            return;
        }

        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            int py = y + offsetSalto(c.nombre());
            Polygon cohete = crearCohete(IZQ + c.x(), py);
            if (cohete.contains(click)) {
                iniciarSalto(c.nombre());
                return;
            }
            y += ALTO;
        }

        y = 35;
        for (Pista.Estado c : vista.corredores()) {
            if (click.y >= y - 10 && click.y < y + ALTO - 10) {
                iniciarSalto(c.nombre());
                return;
            }
            y += ALTO;
        }
    }

    private void iniciarSalto(String nombre) {
        Salto s = saltos.computeIfAbsent(nombre, k -> new Salto());
        if (s.offsetY == 0) {
            s.velocidadY = -8.0;
        }
    }

    private void actualizarSaltos() {
        for (Salto s : saltos.values()) {
            if (s.offsetY < 0 || s.velocidadY != 0) {
                s.offsetY += s.velocidadY;
                s.velocidadY += 1.2;
                if (s.offsetY >= 0) {
                    s.offsetY = 0;
                    s.velocidadY = 0;
                }
            }
        }
    }

    private int offsetSalto(String nombre) {
        Salto s = saltos.get(nombre);
        return s == null ? 0 : (int) Math.round(s.offsetY);
    }

    private void actualizarMouse(Pista.Vista vista) {
        String seleccionado = null;
        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            int py = y + offsetSalto(c.nombre());
            Polygon cohete = crearCohete(IZQ + c.x(), py);

            if (mouse != null && cohete.contains(mouse)) {
                seleccionado = c.nombre();
            }
            y += ALTO;
        }
        pista.acelerar(seleccionado);
    }

}