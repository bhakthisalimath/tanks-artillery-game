package Tanks;

public abstract class Entity {
    protected float x;
    protected float y;

    protected float xVel;
    protected float yVel;

    int animationTimer = -1;

    public Entity(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public abstract void draw(App app);

    public abstract void tick(App app);

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }
}
