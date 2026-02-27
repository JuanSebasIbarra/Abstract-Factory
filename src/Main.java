// ===== 1. Product Interfaces =====

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

interface Window {
    void draw(String wallpaperPath);
}

// Se eliminó la interfaz Button y los productos Button; el UI ya no tendrá el botón "Haz click".


// Panel que puede pintar un fondo (wallpaper) escalado
class DesktopPanel extends JPanel {
    private BufferedImage image;

    public DesktopPanel(BufferedImage img) {
        this.image = img;
    }

    public void setImage(BufferedImage img) {
        this.image = img;
        repaint();
    }

    public BufferedImage getImage() {
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image != null) {
            // escalar la imagen manteniendo proporción para cubrir el panel
            int pw = getWidth();
            int ph = getHeight();
            float imgRatio = (float) image.getWidth() / image.getHeight();
            float panelRatio = (float) pw / ph;

            int drawW, drawH;
            if (panelRatio > imgRatio) {
                drawW = pw;
                drawH = Math.round(pw / imgRatio);
            } else {
                drawH = ph;
                drawW = Math.round(ph * imgRatio);
            }

            int x = (pw - drawW) / 2;
            int y = (ph - drawH) / 2;

            g.drawImage(image, x, y, drawW, drawH, this);
        }
    }
}


// ===== 2. KDE Window (Swing) =====

class KDEWindow implements Window {
    private String title;

    public KDEWindow(String title) {
        this.title = title;
    }

    public void draw(String wallpaperPath) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title + " - KDE Theme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);

            BufferedImage bg = Main.loadImageSafe(wallpaperPath);
            DesktopPanel desktop = new DesktopPanel(bg);
            desktop.setLayout(new BorderLayout());

            // Panel transparente para controles en la parte inferior
            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);

            // Botón de inicio a la izquierda
            JButton startBtn = new JButton("Inicio");
            startBtn.setFocusPainted(false);

            // Crear menú emergente
            JPopupMenu startMenu = Main.buildStartMenu(frame, desktop);
            startBtn.addActionListener(e -> startMenu.show(startBtn, 0, startBtn.getHeight()));

            JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT));
            leftBox.setOpaque(false);
            leftBox.add(startBtn);

            bottom.add(leftBox, BorderLayout.WEST);

            // Centro: etiqueta de bienvenida en vez del botón
            JLabel welcome = new JLabel("Bienvenido - KDE Theme", SwingConstants.CENTER);
            welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
            welcome.setOpaque(false);

            JPanel centerBox = new JPanel(new GridBagLayout());
            centerBox.setOpaque(false);
            centerBox.add(welcome);

            desktop.add(centerBox, BorderLayout.CENTER);
            desktop.add(bottom, BorderLayout.SOUTH);

            frame.setContentPane(desktop);
            frame.setVisible(true);
        });
    }
}


// ===== 3. GNOME Window (Swing) =====

class GNOMEWindow implements Window {
    private String title;

    public GNOMEWindow(String title) {
        this.title = title;
    }

    public void draw(String wallpaperPath) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title + " - GNOME Theme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);

            BufferedImage bg = Main.loadImageSafe(wallpaperPath);
            DesktopPanel desktop = new DesktopPanel(bg);
            desktop.setLayout(new BorderLayout());

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);

            JButton startBtn = new JButton("Inicio");
            startBtn.setFocusPainted(false);

            JPopupMenu startMenu = Main.buildStartMenu(frame, desktop);
            startBtn.addActionListener(e -> startMenu.show(startBtn, 0, startBtn.getHeight()));

            JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT));
            leftBox.setOpaque(false);
            leftBox.add(startBtn);

            bottom.add(leftBox, BorderLayout.WEST);

            JLabel welcome = new JLabel("Bienvenido - GNOME Theme", SwingConstants.CENTER);
            welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
            welcome.setOpaque(false);
            welcome.setForeground(new Color(0xFFFFFF));

            JPanel centerBox = new JPanel(new GridBagLayout());
            centerBox.setOpaque(false);
            centerBox.add(welcome);

            desktop.add(centerBox, BorderLayout.CENTER);
            desktop.add(bottom, BorderLayout.SOUTH);

            frame.setContentPane(desktop);
            frame.setVisible(true);
        });
    }
}


// ===== 4. Abstract Factory =====

interface GUIFactory {
    Window createWindow(String title);
}


// ===== 5. Concrete Factories =====

class KDEFactory implements GUIFactory {
    public Window createWindow(String title) {
        return new KDEWindow(title);
    }
}

class GNOMEFactory implements GUIFactory {
    public Window createWindow(String title) {
        return new GNOMEWindow(title);
    }
}


// ===== 6. Client =====

class LinuxSystem {

    private Window window;

    public LinuxSystem(GUIFactory factory, String title) {
        window = factory.createWindow(title);
    }

    public void render(String wallpaperPath) {
        window.draw(wallpaperPath);
    }
}


// ===== 7. Utilidades y Main =====

public class Main {

    public static BufferedImage loadImageSafe(String path) {
        if (path == null || path.isEmpty()) return null;
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            return ImageIO.read(f);
        } catch (IOException ex) {
            // no lanzar excepción en la EDT; retornar null y mostrar mensaje en consola
            System.err.println("Error cargando imagen: " + ex.getMessage());
            return null;
        }
    }

    public static JPopupMenu buildStartMenu(JFrame owner, DesktopPanel desktop) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem settings = new JMenuItem("Configuración");
        settings.addActionListener(e -> JOptionPane.showMessageDialog(owner, "Panel de configuración (demo)"));

        JMenuItem changeBg = new JMenuItem("Cambiar fondo...");
        changeBg.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int res = chooser.showOpenDialog(owner);
            if (res == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                BufferedImage img = loadImageSafe(f.getAbsolutePath());
                if (img != null) {
                    desktop.setImage(img);
                } else {
                    JOptionPane.showMessageDialog(owner, "No se pudo cargar la imagen seleccionada.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JMenuItem about = new JMenuItem("Acerca de");
        about.addActionListener(e -> JOptionPane.showMessageDialog(owner, "Demo AbstractFactory - Swing\nTheme/Wallpaper demo"));

        JMenuItem exit = new JMenuItem("Salir");
        exit.addActionListener(e -> System.exit(0));

        menu.add(settings);
        menu.add(changeBg);
        menu.addSeparator();
        menu.add(about);
        menu.add(exit);

        return menu;
    }

    public static void main(String[] args) {
        // args[0] = theme (kde|gnome), args[1] = optional wallpaper path
        String choice = "kde"; // default
        String wallpaper = null;

        if (args.length > 0) {
            choice = args[0].toLowerCase();
            if (args.length > 1) wallpaper = args[1];
        } else {
            String env = System.getenv("GUI_THEME");
            if (env != null && !env.isEmpty()) {
                choice = env.toLowerCase();
            }
            String wp = System.getenv("GUI_WALLPAPER");
            if (wp != null && !wp.isEmpty()) wallpaper = wp;
        }

        GUIFactory factory;
        if (choice.equals("gnome") || choice.equals("dark")) {
            factory = new GNOMEFactory();
            System.out.println("Usando tema: GNOME/dark");
        } else {
            factory = new KDEFactory();
            System.out.println("Usando tema: KDE/light (por defecto)");
        }

        LinuxSystem system = new LinuxSystem(factory, "Demo AbstractFactory Swing");
        system.render(wallpaper);
    }
}