package Tanks;

public interface Explodable {

    public void explode();
    public boolean isAnimationFinished();
    public default int getAnimationFrames() {
        return Missile.ANIMATION_FRAMES;
    }

    public int getAnimationTimer();

    public void incrementAnimation();

    public default float getRadius() {
        return 15f;
    }

    public default boolean animate(App app, float x, float y) {
        if (this.getAnimationTimer() > 0) {
            app.noStroke();
            app.fill(255,0,0);
            float r1 = this.getRadius()*2*(this.getAnimationTimer()/((float)this.getAnimationFrames()));
            app.ellipse(x,y,r1,r1);

            app.fill(255,142,36);
            app.ellipse(x,y,r1*0.5f,r1*0.5f);

            app.fill(255,255,170);
            app.ellipse(x,y,r1*0.2f,r1*0.2f);

            this.incrementAnimation();
            return true;
        }
        return false;
    }
}
