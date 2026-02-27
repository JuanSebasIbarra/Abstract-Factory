// ===== 1. Product Interfaces =====

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

interface Window {
    void draw(Button button);
}

interface Button {
    JButton getComponent();
}


// ===== 2. KDE Products (Swing) =====

class KDEWindow implements Window {
    private String title;

    public KDEWindow(String title) {
        this.title = title;
    }

    public void draw(Button button) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title + " - KDE Theme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 200);
            frame.setLocationRelativeTo(null);

            JPanel panel = new JPanel();
            panel.setBackground(new Color(0xEAEAFF)); // light bluish
            panel.setLayout(new GridBagLayout());

            JButton btn = button.getComponent();
            panel.add(btn);

            frame.setContentPane(panel);
            frame.setVisible(true);
        });
    }
}

class KDEButton implements Button {
    private String text;

    public KDEButton(String text) {
        this.text = text;
    }

    public JButton getComponent() {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(0xFFFFFF));
        btn.setForeground(new Color(0x000000));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(0x9AA7FF)));
        btn.addActionListener(e -> JOptionPane.showMessageDialog(null, "KDE button clicked!"));
        return btn;
    }
}


// ===== 3. GNOME Products (Swing) =====

class GNOMEWindow implements Window {
    private String title;

    public GNOMEWindow(String title) {
        this.title = title;
    }

    public void draw(Button button) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title + " - GNOME Theme");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 200);
            frame.setLocationRelativeTo(null);

            JPanel panel = new JPanel();
            panel.setBackground(new Color(0x2B2B2B)); // dark background
            panel.setLayout(new GridBagLayout());

            JButton btn = button.getComponent();
            // adjust button look for dark theme if needed
            btn.setBackground(new Color(0x3C3F41));
            btn.setForeground(new Color(0xFFFFFF));

            panel.add(btn);

            frame.setContentPane(panel);
            frame.setVisible(true);
        });
    }
}

class GNOMEButton implements Button {
    private String text;

    public GNOMEButton(String text) {
        this.text = text;
    }

    public JButton getComponent() {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> JOptionPane.showMessageDialog(null, "GNOME button clicked!"));
        return btn;
    }
}


// ===== 4. Abstract Factory =====

interface GUIFactory {
    Window createWindow(String title);
    Button createButton(String text);
}


// ===== 5. Concrete Factories =====

class KDEFactory implements GUIFactory {
    public Window createWindow(String title) {
        return new KDEWindow(title);
    }

    public Button createButton(String text) {
        return new KDEButton(text);
    }
}

class GNOMEFactory implements GUIFactory {
    public Window createWindow(String title) {
        return new GNOMEWindow(title);
    }

    public Button createButton(String text) {
        return new GNOMEButton(text);
    }
}


// ===== 6. Client =====

class LinuxSystem {

    private Window window;
    private Button button;

    public LinuxSystem(GUIFactory factory, String title, String buttonText) {
        window = factory.createWindow(title);
        button = factory.createButton(buttonText);
    }

    public void render() {
        window.draw(button);
    }
}


// ===== 7. Main =====

public class Main {

    public static void main(String[] args) {
        String choice = "kde"; // default
        if (args.length > 0) {
            choice = args[0].toLowerCase();
        } else {
            String env = System.getenv("GUI_THEME");
            if (env != null && !env.isEmpty()) {
                choice = env.toLowerCase();
            }
        }

        GUIFactory factory;
        if (choice.equals("gnome") || choice.equals("dark")) {
            factory = new GNOMEFactory();
            System.out.println("Usando tema: GNOME/dark");
        } else {
            factory = new KDEFactory();
            System.out.println("Usando tema: KDE/light (por defecto)");
        }

        LinuxSystem system = new LinuxSystem(factory, "Demo AbstractFactory Swing", "Haz click");
        system.render();
    }
}