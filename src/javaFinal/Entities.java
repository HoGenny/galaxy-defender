package javaFinal;

import java.awt.*;
import java.util.ArrayList;

class ScoreEntry implements Comparable<ScoreEntry> {
    private final String name;
    private int score;

    public ScoreEntry(String name, int score) {
        this.name = name;
        this.score = score;
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public void setScore(int s) { score = s; }

    @Override public int compareTo(ScoreEntry o) {
        return o.score - this.score;
    }
}

class Player {
    private int x, y;
    private final int w = 50, h = 50;
    private int hp = 3;
    private int powerLevel = 1;

    private final Image image = Toolkit.getDefaultToolkit().getImage("images/player.png");

    public Player(int x, int y) { this.x = x; this.y = y; }

    public void reset(int x, int y) { this.x = x; this.y = y; hp = 3; powerLevel = 1; }

    public void draw(Graphics g) {
        if (image.getWidth(null) > 0) g.drawImage(image, x, y, w, h, null);
        else {
            g.setColor(Color.YELLOW); g.fillRect(x, y, w, h);
            g.setColor(Color.WHITE); g.drawRect(x, y, w, h);
        }
    }

    public void move(boolean up, boolean down, boolean left, boolean right, int W, int H) {
        int speed = 5;
        if (left && x > 0) x -= speed;
        if (right && x < W - (w + 15)) x += speed;
        if (up && y > 0) y -= speed;
        if (down && y < H - (h + 40)) y += speed;
    }

    public Rectangle getRect() { return new Rectangle(x, y, w, h); }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getW() { return w; }
    public int getHp() { return hp; }
    public int getPowerLevel() { return powerLevel; }

    public void setHp(int hp) { this.hp = hp; }
    public void setPowerLevel(int p) { this.powerLevel = p; }
}

class Enemy {
    protected int x, y;
    protected int w = 50, h = 50;
    protected int speed;
    protected double time;
    protected final int imgNum;
    protected final Image image;

    public Enemy(int x, int y, int stage) {
        this.x = x; this.y = y;
        this.speed = 2 + stage;
        this.time = Math.random() * 10;
        this.imgNum = (stage - 1) % 3 + 1;
        this.image = Toolkit.getDefaultToolkit().getImage("images/enemy" + imgNum + ".png");
    }

    public void update(ArrayList<Missile> enemyMissiles, Player p) {
        y += speed;
        x += Math.sin(time) * 3;
        time += 0.1;

        if (Math.random() < 0.005 * speed) {
            double angle = Math.toDegrees(Math.atan2(p.getY() - y, p.getX() - x));
            enemyMissiles.add(Missile.enemy(x + w/2.0, y + h, angle, 4 + speed));
        }
    }

    public void draw(Graphics g) {
        if (image.getWidth(null) > 0) g.drawImage(image, x, y, w, h, null);
        else {
            if (imgNum == 1) g.setColor(Color.RED);
            else if (imgNum == 2) g.setColor(Color.MAGENTA);
            else g.setColor(Color.PINK);
            g.fillRect(x, y, w, h);
        }
    }

    public Rectangle getRect() { return new Rectangle(x, y, w, h); }

    public int getX() { return x; }
    public int getY() { return y; }
}

class Boss {
    private int x, y;
    private final int w = 100, h = 100;
    private int hp, maxHp;
    private int direction = 2;
    private int patternTimer = 0;
    private final int stageDifficulty;

    private final Image image;

    public Boss(int x, int y, int stage) {
        this.x = x; this.y = y;
        this.stageDifficulty = stage;
        this.hp = stage * 100;
        this.maxHp = hp;
        int imgNum = (stage - 1) % 3 + 1;
        this.image = Toolkit.getDefaultToolkit().getImage("images/boss" + imgNum + ".png");
    }

    public void update(ArrayList<Missile> enemyMissiles, Player p) {
        x += direction;
        if (x < 0 || x > 380) direction *= -1;

        patternTimer++;
        int fireRate = Math.max(10, 30 - (stageDifficulty * 2));

        if (patternTimer < 150) {
            if (patternTimer % fireRate == 0) {
                for (int angle = 60; angle <= 120; angle += 20)
                    enemyMissiles.add(Missile.enemy(x + w/2.0, y + h, angle, 5));
            }
        } else if (patternTimer < 300) {
            if (patternTimer % (fireRate/2 + 5) == 0) {
                double angle = Math.toDegrees(Math.atan2(p.getY() - y, p.getX() - x));
                enemyMissiles.add(Missile.enemy(x + w/2.0, y + h, angle, 7));
            }
        } else if (patternTimer < 450) {
            if (patternTimer % (fireRate * 2) == 0) {
                for (int angle = 0; angle < 360; angle += 30)
                    enemyMissiles.add(Missile.enemy(x + w/2.0, y + h/2.0, angle, 4));
            }
        } else {
            patternTimer = 0;
        }
    }

    public void draw(Graphics g) {
        if (image.getWidth(null) > 0) g.drawImage(image, x, y, w, h, null);
        else {
            g.setColor(new Color(100, 0, 200));
            g.fillRect(x, y, w, h);
            g.setColor(Color.WHITE);
            g.drawString("BOSS", x + 10, y + 50);
        }

        g.setColor(Color.RED);   g.fillRect(x, y - 10, 100, 5);
        g.setColor(Color.GREEN); g.fillRect(x, y - 10, (int)((double)hp/maxHp*100), 5);
        g.setColor(Color.WHITE); g.drawString("BOSS " + stageDifficulty, x + 30, y - 15);
    }

    public Rectangle getRect() { return new Rectangle(x, y, w, h); }

    public void damage(int d) { hp -= d; }
    public boolean isDead() { return hp <= 0; }
}

class Missile {
    private double x, y, dx, dy;
    private final int w = 8, h = 8;
    private final boolean enemy;

    private Missile(double x, double y, double angle, double speed, boolean enemy) {
        this.x = x; this.y = y; this.enemy = enemy;
        this.dx = Math.cos(Math.toRadians(angle)) * speed;
        this.dy = Math.sin(Math.toRadians(angle)) * speed;
    }

    public static Missile player(double x, double y, double angle, double speed) {
        return new Missile(x, y, angle, speed, false);
    }

    public static Missile enemy(double x, double y, double angle, double speed) {
        return new Missile(x, y, angle, speed, true);
    }

    public void move() { x += dx; y += dy; }

    public void draw(Graphics g) {
        g.setColor(enemy ? Color.ORANGE : Color.RED);
        g.fillOval((int)x, (int)y, w, h);
    }

    public Rectangle getRect() { return new Rectangle((int)x, (int)y, w, h); }

    public boolean outOfBounds(int W, int H) {
        return x < -50 || x > W + 50 || y < -50 || y > H + 50;
    }

    public double getY() { return y; }
}

class Item {
    public static final int TYPE_POWER = 0;
    public static final int TYPE_HEAL  = 1;

    private int x, y;
    private final int type;

    public Item(int x, int y, int type) {
        this.x = x; this.y = y; this.type = type;
    }

    public void update() { y += 5; }

    public void draw(Graphics g) {
        g.setColor(type == TYPE_POWER ? Color.CYAN : Color.GREEN);
        g.fillOval(x, y, 20, 20);
        g.setColor(Color.BLACK);
        g.drawString(type == TYPE_POWER ? "P" : "H", x + 6, y + 15);
    }

    public Rectangle getRect() { return new Rectangle(x, y, 20, 20); }

    public int getY() { return y; }
    public int getX() { return x; }
    public int getType() { return type; }
}
