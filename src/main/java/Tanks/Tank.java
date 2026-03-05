package Tanks;

import java.awt.*;

public class Tank extends Entity implements Explodable {

    public static float maxHealth = 100;

    private boolean isHuman = false;
    private char player;

    private float power = 4f;
    private float fuel = 250f;
    public static float maxPower = 8;
    private float health = 100; //power is bounded by health

    public Level level;

    /**
     * Is a parachute currently deployed?
     * 0: no, and not falling
     * 1: yes, and falling
     * 2: no, and falling (none were available - the player had 0 parachutes, so one couldn't be deployed
     */
    private int paradeploy;

    /**
     * Angle in radians
     * -pi/2 = completely left, +pi/2 = completely right
     */
    private double angle = 0.0;
    public Color color;
    private float explosionRadius = 15f;

    /**
     * For projectiles that cause this tank to fall due to gravity, record the originating player here for the purpose of
     * adding score for any damage that results from this tank falling
     */
    private char hitBy;
    public Tank(float x, float y, boolean humanPlayer, char player, Level level) {
        super(x,y);
        this.isHuman = humanPlayer;
        this.player = player;
        /*if (isHuman) {
            this.color = new Color(App.random.nextInt(255), App.random.nextInt(255), App.random.nextInt(255));
        } else {
            this.color = Color.black;
        }*/
        this.level = level;
    }

    public void setY(float y) {
        this.y = y;
    }

    public char getChar() {
        return this.player;
    }

    @Override
    public void draw(App app) {
        float y = App.HEIGHT-super.y-3;
        if (this.animate(app, x, y)) return;

        this.color = app.colourMapping.get(player);
        if (this.y > level.getHeightmap()[(int)this.x]+1) {
            if (paradeploy == 0) {
                Integer parachutes = app.parachutes.get(this.getChar());
                if (parachutes == 0) {
                    //no parachutes available
                    paradeploy = 2;
                } else {
                    app.parachutes.put(this.getChar(), parachutes - 1);
                    paradeploy = 1;
                }

            }
            float reduceY = (60.0f / App.FPS);
            if (paradeploy == 1) {
                app.image(app.parachute, x - 32, y - 60);
                this.y -= reduceY;
            } else if (paradeploy == 2) {
                this.y -= 2*reduceY;
                this.damage(2*reduceY);
                if (hitBy != this.getChar()) {
                    int score = app.scoreboard.get(hitBy);
                    app.scoreboard.put(hitBy, (int) (score+2*reduceY));
                }
            }
        } else {
            paradeploy = 0;
        }

        app.strokeWeight(4);
        app.stroke(0,0,0);
        app.line(x,y,x+(float)(15*Math.sin(angle)), y-(float)(15*Math.cos(angle)));
        app.stroke(color.getRed(), color.getGreen(), color.getBlue());
        app.line(x-5, y-2, x+5, y-2);
        app.line(x-8, y+2, x+8, y+2);

    }

    public void changeAngle(float v) {
        this.angle += v*(60.0/App.FPS);
        if (this.angle > Math.PI/2) {
            this.angle = (float)(Math.PI/2);
        } else if (this.angle < -Math.PI/2) {
            this.angle = -(float)(Math.PI/2);
        }
    }

    public void move(float v) {
        if (this.getFuel() <= 0) return;
        if (this.y > level.getHeightmap()[(int)this.x]+1) {
            //parachute
            return;
        }
        this.x += (v*60)/App.FPS;
        if (this.x > App.WIDTH) {
            this.x = App.WIDTH;
        }
        if (this.x < 0) {
            this.x = 0;
        }
        this.y = level.getHeightmap()[(int)this.x];
        this.fuel -= Math.abs(v);
    }

    public void changePower(float v) {
        this.power += v*(60.0/App.FPS);
        if (this.power/maxPower > this.health/maxHealth) { //power cannot go above health
            this.power = (this.health/maxHealth) * maxPower;
            return;
        }

        if (this.power > maxPower) {
            this.power = 10;
        } else if (this.power < 0) {
            this.power = 0;
        }
    }

    public void setHitBy(char c) {
        this.hitBy = c;
    }

    public float getPower() {
        return this.power;
    }

    public float getFuel() {
        return this.fuel;
    }

    public float getHealth() {
        return this.health;
    }

    public float damage(float f) {
        this.health -= f;
        changePower(0);
        if (this.health <= 0) {
            this.explode();
            return f+this.health;
        }
        return f;
    }

    public double getAngle() {
        return this.angle;
    }

    @Override
    public void tick(App app) {
        if (super.y < -5 && this.health > 0) {
            this.explode(30f);
            this.health = 0;
        }
    }

    public Missile fireMissile() {
        return new Missile(super.x, App.HEIGHT-super.y-3, angle, power+1, getChar());
    }

    @Override
    public void explode() {
        this.animationTimer = 1;
    }

    public void explode(float f) {
        this.explosionRadius = f;
        explode();
    }

    @Override
    public float getRadius() {
        return explosionRadius;
    }

    @Override
    public int getAnimationTimer() {
        return this.animationTimer;
    }

    @Override
    public void incrementAnimation() {
        this.animationTimer += 1;
    }

    @Override
    public boolean isAnimationFinished() {
        return this.animationTimer == this.getAnimationFrames();
    }
}
