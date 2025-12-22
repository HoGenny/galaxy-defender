package javaFinal;

import javax.swing.*;

public class ShootingGame extends JFrame {
    public static final int W = 500;
    public static final int H = 700;

    public ShootingGame() {
        setTitle("Galaxy Defender: Infinite Stages");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(W, H);
        setResizable(false);

        add(new GamePanel(W, H));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ShootingGame::new);
    }
}