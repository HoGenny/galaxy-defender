package javaFinal;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;

public class GameWorld {
    private final int w, h;

    private final SoundManager sound = new SoundManager();

    private final Image heartImg = Toolkit.getDefaultToolkit().getImage("images/heart.png");

    private final Player player;

    private final ArrayList<Missile> playerMissiles = new ArrayList<>();
    private final ArrayList<Missile> enemyMissiles  = new ArrayList<>();
    private final ArrayList<Enemy> enemyList        = new ArrayList<>();
    private final ArrayList<Item> itemList          = new ArrayList<>();

    private Boss boss = null;

    private boolean gameOver = false;

    private int score = 0;
    private int stage = 1;
    private int nextBossScore = 1000;
    private int spawnTimer = 0;

    private boolean stageClearMsg = false;
    private int msgTimer = 0;

    private boolean inBossFight = false;

    // 이동 입력
    private boolean up, down, left, right;

    // 하이스코어
    private final ArrayList<ScoreEntry> highScores = new ArrayList<>();
    private static final String SCORE_FILE = "scores.txt";
    private static final int HIGH_SCORE_KEEP = 5;

    public GameWorld(int w, int h) {
        this.w = w; this.h = h;
        this.player = new Player(225, 600);

        sound.playSound("sounds/bgm.wav", true);
        loadScores();
    }

    public void setMoveInput(boolean up, boolean down, boolean left, boolean right) {
        this.up = up; this.down = down; this.left = left; this.right = right;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void update() {
        player.move(up, down, left, right, w, h);

        // 스테이지 메시지 타이머
        if (stageClearMsg) {
            msgTimer++;
            if (msgTimer > 150) {
                stageClearMsg = false;
                msgTimer = 0;
            }
        }

        // 미사일 이동
        updateMissiles();

        // 보스 조건
        if (!inBossFight && score >= nextBossScore) {
            startBossFight();
        }

        // 적/보스 업데이트
        if (inBossFight && boss != null) {
            boss.update(enemyMissiles, player);
        } else {
            spawnEnemies();
            updateEnemies();
        }

        // 아이템 업데이트
        updateItems();

        // 충돌 처리
        checkCollisions();
    }

    public void playerShoot() {
        sound.playSound("sounds/shoot.wav", false);

        if (player.getPowerLevel() == 1) {
            playerMissiles.add(Missile.player(player.getX() + player.getW()/2 - 2, player.getY(), -90, 10));
        } else {
            playerMissiles.add(Missile.player(player.getX(), player.getY(), -90, 10));
            playerMissiles.add(Missile.player(player.getX() + player.getW(), player.getY(), -90, 10));
        }
    }

    public void draw(Graphics g) {
        // 엔티티
        player.draw(g);
        for (Missile m : playerMissiles) m.draw(g);
        for (Missile m : enemyMissiles) m.draw(g);
        for (Enemy e : enemyList) e.draw(g);
        for (Item it : itemList) it.draw(g);
        if (boss != null) boss.draw(g);

        // HUD
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 30);
        g.drawString("Stage: " + stage, 10, 60);

        if (!inBossFight) {
            g.setFont(new Font("Arial", Font.PLAIN, 12));
            g.drawString("Next Boss: " + (nextBossScore - score), 10, 80);
        }

        // 하트 표시
        drawHearts(g);

        // 스테이지 클리어 메시지
        if (stageClearMsg) {
            g.setColor(Color.CYAN);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("STAGE " + stage, 150, 300);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Enemy Power Up!", 170, 340);
        }

        // GAME OVER 패널
        if (gameOver) drawGameOver(g);
    }

    public void reset() {
        score = 0;
        stage = 1;
        nextBossScore = 1000;
        spawnTimer = 0;
        stageClearMsg = false;
        msgTimer = 0;

        player.reset(225, 600);

        playerMissiles.clear();
        enemyMissiles.clear();
        enemyList.clear();
        itemList.clear();
        boss = null;
        inBossFight = false;

        gameOver = false;
        sound.playSound("sounds/bgm.wav", true);
    }

    // ---------------- 내부 로직 ----------------

    private void updateMissiles() {
        for (int i = 0; i < playerMissiles.size(); i++) {
            Missile m = playerMissiles.get(i);
            m.move();
            if (m.getY() < -20) { playerMissiles.remove(i--); }
        }

        for (int i = 0; i < enemyMissiles.size(); i++) {
            Missile m = enemyMissiles.get(i);
            m.move();
            if (m.outOfBounds(w, h)) { enemyMissiles.remove(i--); }
        }
    }

    private void spawnEnemies() {
        spawnTimer++;
        int spawnRate = 60 - (stage * 5);
        if (spawnRate < 10) spawnRate = 10;

        if (spawnTimer > spawnRate) {
            int randomX = (int)(Math.random() * (w - 65));
            enemyList.add(new Enemy(randomX, -50, stage));
            spawnTimer = 0;
        }
    }

    private void updateEnemies() {
        for (int i = 0; i < enemyList.size(); i++) {
            Enemy e = enemyList.get(i);
            e.update(enemyMissiles, player);
            if (e.getY() > h + 50) enemyList.remove(i--);
        }
    }

    private void updateItems() {
        for (int i = 0; i < itemList.size(); i++) {
            Item it = itemList.get(i);
            it.update();
            if (it.getY() > h + 50) itemList.remove(i--);
        }
    }

    private void startBossFight() {
        inBossFight = true;
        enemyList.clear();
        enemyMissiles.clear();
        boss = new Boss(200, 50, stage);
    }

    private void endBossFight() {
        inBossFight = false;
        boss = null;
        enemyMissiles.clear();

        stage++;
        nextBossScore = score + 1500 + (stage * 500);

        stageClearMsg = true;
        player.setHp(3);
    }

    private void checkCollisions() {
        // 플레이어 미사일 vs 적
        for (int i = 0; i < playerMissiles.size(); i++) {
            Missile m = playerMissiles.get(i);

            // 일반 적
            for (int j = 0; j < enemyList.size(); j++) {
                Enemy e = enemyList.get(j);
                if (m.getRect().intersects(e.getRect())) {
                    playerMissiles.remove(i--);
                    enemyList.remove(j);

                    score += 100;
                    sound.playSound("sounds/explosion.wav", false);

                    // 아이템 드랍
                    if (Math.random() < 0.2) {
                        int type = (Math.random() < 0.5) ? Item.TYPE_POWER : Item.TYPE_HEAL;
                        itemList.add(new Item(e.getX(), e.getY(), type));
                    }
                    break;
                }
            }

            // 보스
            if (boss != null && i >= 0 && m.getRect().intersects(boss.getRect())) {
                playerMissiles.remove(i--);
                boss.damage(1);
                if (boss.isDead()) {
                    score += 3000;
                    endBossFight();
                }
            }
        }

        // 플레이어 vs 아이템
        for (int i = 0; i < itemList.size(); i++) {
            Item it = itemList.get(i);
            if (player.getRect().intersects(it.getRect())) {
                if (it.getType() == Item.TYPE_POWER) player.setPowerLevel(2);
                if (it.getType() == Item.TYPE_HEAL && player.getHp() < 5) player.setHp(player.getHp() + 1);
                itemList.remove(i--);
            }
        }

        // 플레이어 vs 적 몸통
        Rectangle pRect = player.getRect();
        for (int i = 0; i < enemyList.size(); i++) {
            if (pRect.intersects(enemyList.get(i).getRect())) {
                enemyList.remove(i--);
                hitPlayer();
            }
        }

        // 플레이어 vs 적 미사일
        Rectangle hitBox = new Rectangle(player.getX() + 15, player.getY() + 15, 20, 20);
        for (int i = 0; i < enemyMissiles.size(); i++) {
            if (hitBox.intersects(enemyMissiles.get(i).getRect())) {
                enemyMissiles.remove(i--);
                hitPlayer();
            }
        }
    }

    private void hitPlayer() {
        player.setHp(player.getHp() - 1);
        if (player.getHp() <= 0) {
            gameOver();
        }
    }

    private void gameOver() {
        gameOver = true;

        String name = JOptionPane.showInputDialog(null, "Game Over! 이니셜 입력:");
        if (name == null || name.trim().isEmpty()) name = "AAA";
        name = name.trim().toUpperCase();
        if (name.length() > 3) name = name.substring(0, 3);

        updateScore(name, score);
        saveScores();
    }

    private void drawHearts(Graphics g) {
        int hp = player.getHp();
        if (hp <= 5) {
            for (int i = 0; i < hp; i++) {
                g.drawImage(heartImg, 300 + (i * 35), 10, 30, 30, null);
            }
        } else {
            g.drawImage(heartImg, 350, 10, 30, 30, null);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("x " + hp, 390, 35);
        }
    }

    private void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(50, 100, 400, 400);

        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("GAME OVER", 100, 180);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("R to Restart", 150, 240);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        for (int i = 0; i < highScores.size(); i++) {
            ScoreEntry e = highScores.get(i);
            g.drawString(String.format("%d. %s  %d", (i + 1), e.getName(), e.getScore()), 150, 300 + (i * 30));
        }
    }

    // ----- Score 저장/로드 (중복 이니셜 최고점 갱신) -----

    private void loadScores() {
        highScores.clear();
        File f = new File(SCORE_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(":");
                if (p.length == 2) {
                    highScores.add(new ScoreEntry(p[0], Integer.parseInt(p[1])));
                }
            }
            Collections.sort(highScores);
            trimScores();
        } catch (Exception ignored) {}
    }

    private void updateScore(String name, int newScore) {
        boolean found = false;
        for (ScoreEntry e : highScores) {
            if (e.getName().equals(name)) {
                if (newScore > e.getScore()) e.setScore(newScore);
                found = true;
                break;
            }
        }
        if (!found) highScores.add(new ScoreEntry(name, newScore));
        Collections.sort(highScores);
        trimScores();
    }

    private void trimScores() {
        if (highScores.size() > HIGH_SCORE_KEEP) {
            highScores.subList(HIGH_SCORE_KEEP, highScores.size()).clear();
        }
    }

    private void saveScores() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SCORE_FILE))) {
            for (ScoreEntry e : highScores) {
                bw.write(e.getName() + ":" + e.getScore());
                bw.newLine();
            }
        } catch (Exception ignored) {}
    }
}
