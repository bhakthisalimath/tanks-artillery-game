package Tanks;

import processing.core.PApplet;
import processing.core.PImage;

import java.awt.*;
import java.util.*;

public class Level {

    private float[] heightmap = new float[App.CELLSIZE*(App.BOARD_WIDTH+1)];
    private ArrayList<Integer> treesX = new ArrayList<>();
    private HashMap<Character, Tank> tanks = new HashMap<>();
    private ArrayList<Character> players = new ArrayList<>();
    private ArrayList<Missile> missiles = new ArrayList<>();
    private ArrayList<Missile> explodingMissiles = new ArrayList<>();
    private PImage background;
    private PImage treeSprite;
    private Color foreground;

    private int currentPlayer = 0;

    private int wind = App.random.nextInt(70)-35;

    public Level(PImage background, Color foreground) {
        this.background = background;
        this.foreground = foreground;
    }

    public Collection<Tank> getTanks() {
        return tanks.values();
    }

    public Tank getTank(char c) {
        return this.tanks.get(c);
    }

    public void addTank(Character p, Tank t) {
        this.tanks.put(p,t);
        this.players.add(p);
    }

    public void addTree(int i) {
        if (i < 0 || i > this.getHeightmap().length) return;
        this.treesX.add(i);
    }

    public void setTreeSprite(PImage pImage) {
        this.treeSprite = pImage;
    }

    public PImage getTreeSprite() {
        return this.treeSprite;
    }

    /**
     *
     * @return starting player
     */
    public Character start() {
        Collections.sort(this.players);
        return this.players.get(0);
    }

    public Character getNextPlayer() {
        if (this.players.size() == 1) return null;
        //System.out.println("Players remaining: "+this.players.size());
        this.currentPlayer++;
        if (this.currentPlayer >= this.players.size()) this.currentPlayer = 0;
        return this.players.get(currentPlayer);
    }

    public float[] getHeightmap() {
        return this.heightmap;
    }

    public ArrayList<Missile> getMissles() {
        return this.missiles;
    }

    public int getWind() {
        return this.wind;
    }

    public void addWind(int v) {
        this.wind += v;
    }

    public void draw(App app) {
        app.image(background, 0, App.TOPBAR);

        app.strokeWeight(1);
        app.stroke(this.foreground.getRed(), this.foreground.getGreen(), this.foreground.getBlue());
        for (int i = 0; i < heightmap.length; i++) {
            app.line(i, App.HEIGHT-heightmap[i], i, App.HEIGHT);
        }

        int aniFinished = 0;
        for (Tank tank : this.getTanks()) {
            tank.draw(app);
            tank.tick(app);
            if (tank.isAnimationFinished()) {
                aniFinished++;
            }
        }
        if (aniFinished > 0) {
            for (Tank t : new ArrayList<>(this.getTanks())) {
                if (t.isAnimationFinished()) {
                    this.tanks.remove(t.getChar());
                    this.players.remove(Character.valueOf(t.getChar()));
                    this.currentPlayer--;
                }
            }
        }

        if (wind >= 0) {
            app.image(app.getImage("wind.png"), App.WIDTH-100, 0, 50, 50);
        } else {
            app.image(app.getImage("wind-1.png"), App.WIDTH-100, 0, 50, 50);
        }
        app.fill(0);
        app.text(String.format("%2d", Math.abs(wind)), App.WIDTH-45, 30);

        for (Integer t : treesX) {
            app.image(treeSprite, t-16, App.HEIGHT-this.heightmap[t.intValue()]-29, 32, 32);
            //app.ellipse(t, App.HEIGHT-this.heightmap[t.intValue()], 5, 5);
        }
    }

    public void tick(App app) {
        for (int i = 0; i < missiles.size(); i++) {
            Missile m = missiles.get(i);
            m.draw(app);
            m.tick(app);
            if (m.getX() < 0 || m.getX() > App.WIDTH) {
                missiles.remove(i);
                i--;
                //app.nextTurn();
            }
            else if (m.getY() < this.getHeightmap()[(int)m.getX()]) {
                //hit
                missiles.remove(i);
                i--;
                m.explode();
                explodingMissiles.add(m);
            }
        }

        int totalExplodingNow = 0;
        for (int i = 0; i < explodingMissiles.size(); i++) {
            Missile m = explodingMissiles.get(i);
            m.draw(app);
            if (m.isAnimationFinished()) {
                //count how many are exploding
                totalExplodingNow += 1;
            }
        }
        HashMap<Integer, Set<Tank>> tanksByXValue = new HashMap<>();
        if (totalExplodingNow > 0) {
            for (Tank t : this.getTanks()) {
                int x = (int)t.getX();
                Set<Tank> v = tanksByXValue.get(x);
                if (v == null) {
                    v = new HashSet<>();
                    tanksByXValue.put(x, v);
                }
                v.add(t);
            }
        }

        //calculate terrain damage
        for (int i = 0; i < explodingMissiles.size(); i++) {
            Missile m = explodingMissiles.get(i);
            if (m.isAnimationFinished()) {
                //radius 30 damage area
                explodingMissiles.remove(i);
                i--;
                for (int i2 = -m.getDamageRadius(); i2 < m.getDamageRadius(); i2++) {
                    int x = (int)(m.getX()+i2);
                    if (x < 0 || x >= heightmap.length) continue;
                    float deduction = 0;
                    double curve = Math.sqrt(Math.pow(m.getDamageRadius(),2) - Math.pow(i2,2));
                    if (heightmap[x] > m.getY()) {
                        deduction += Math.min(heightmap[x]-m.getY(), curve)+curve;
                    } else {
                        double xplThreshold = m.getY()-curve;
                        if (xplThreshold < heightmap[x]) {
                            deduction = (float)(heightmap[x]-xplThreshold);
                        }
                    }
                    heightmap[x] -= deduction;

                    //check if there are any tanks at this x position. If so, then need to record hitBy attribute in
                    //its object for the purpose of increasing the originator of the projectile's score
                    Set<Tank> onTop = tanksByXValue.get(x);
                    if (onTop != null) {
                        for (Tank t : onTop) {
                            t.setHitBy(m.getOriginator());
                        }
                    }
                }

                float damageDealt = app.scoreboard.get(m.getOriginator());
                for (Tank t : tanks.values()) {
                    double d = App.dist(m.getX(), m.getY(), t.getX(), t.getY());
                    if (d < m.getDamageRadius()) {
                        float damage = t.damage((float) (m.getHpDamage()*(1 - d/m.getDamageRadius())));
                        if (t.getChar() != m.getOriginator()) { //only increment score for shots hitting not yourself
                            damageDealt += damage;
                        }
                    }
                }
                app.scoreboard.put(m.getOriginator(), Math.round(damageDealt));

                //next turn
                //app.nextTurn();
            }
        }
    }
}
