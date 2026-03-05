package Tanks;

import java.awt.*;

public class Missile extends Entity implements Explodable {

    static int ANIMATION_FRAMES = App.FPS/6;

    float radius = 6f;
    int damageRadius = 30;
    float hpDamage = damageRadius*2;

    private Character originator;

    public Missile(float x, float y, double angle, double power, Character originator) {
        super(x, y);
        this.xVel = (float) (Math.sin(angle) * power);
        this.yVel = (float) (Math.cos(angle) * power);
        this.originator = originator;
    }

    @Override
    public void draw(App app) {
        if (this.animate(app, x, y)) return;
        app.strokeWeight(4);
        Color color = app.colourMapping.get(originator);
        app.stroke(color.getRed(), color.getGreen(), color.getBlue());
        app.ellipse(x, y, radius, radius);
    }

    @Override
    public void tick(App app) {
        this.x += this.xVel*(60.0/App.FPS);
        this.y -= this.yVel*(60.0/App.FPS);
        this.yVel += app.gravity*(60.0/App.FPS);
        this.xVel += (app.getCurrentLevel().getWind() / 2000.0f)*(60.0/App.FPS);
    }

    public int getDamageRadius() {
        return this.damageRadius;
    }

    public float getHpDamage() {
        return this.hpDamage;
    }

    public Character getOriginator() {
        return this.originator;
    }

    @Override
    public float getY() {
        return App.HEIGHT - this.y;
    }

    @Override
    public void explode() {
        this.animationTimer = 1;
    }

    @Override
    public float getRadius() {
        return this.damageRadius;
    }

    @Override
    public boolean isAnimationFinished() {
        return this.animationTimer == ANIMATION_FRAMES;
    }

    @Override
    public void incrementAnimation() {
        this.animationTimer += 1;
    }

    @Override
    public int getAnimationTimer() {
        return this.animationTimer;
    }

}
