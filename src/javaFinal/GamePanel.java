package javaFinal;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class GamePanel extends JPanel implements Runnable, KeyListener {
    private final int w, h;

    private Thread gameThread;
    private boolean running = true;

    private final Image bgImg = Toolkit.getDefaultToolkit().getImage("images/space.jpg");
    private int bgY = 0;

    private final GameWorld world;

    // 입력 플래그
    private boolean up, down, left, right;
    private boolean spacePressed; // 연사 방지용

    public GamePanel(int w, int h) {
        this.w = w;
        this.h = h;

        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        world = new GameWorld(w, h);
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    @Override
    public void run() {
        while (running) {
            try {
                // 배경 스크롤
                bgY += 2;
                if (bgY >= h) bgY = 0;

                world.setMoveInput(up, down, left, right);

                if (!world.isGameOver()) {
                    world.update();
                }

                repaint();
                Thread.sleep(16);
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 배경
        if (bgImg.getWidth(null) > 0) {
            g.drawImage(bgImg, 0, bgY, w, h, null);
            g.drawImage(bgImg, 0, bgY - h, w, h, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, w, h);
        }

        world.draw(g);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (world.isGameOver()) {
            if (key == KeyEvent.VK_R) world.reset();
            return;
        }

        if (key == KeyEvent.VK_LEFT) left = true;
        if (key == KeyEvent.VK_RIGHT) right = true;
        if (key == KeyEvent.VK_UP) up = true;
        if (key == KeyEvent.VK_DOWN) down = true;

        if (key == KeyEvent.VK_SPACE && !spacePressed) {
            spacePressed = true;
            world.playerShoot();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT) left = false;
        if (key == KeyEvent.VK_RIGHT) right = false;
        if (key == KeyEvent.VK_UP) up = false;
        if (key == KeyEvent.VK_DOWN) down = false;

        if (key == KeyEvent.VK_SPACE) spacePressed = false;
    }

    @Override public void keyTyped(KeyEvent e) {}
}
