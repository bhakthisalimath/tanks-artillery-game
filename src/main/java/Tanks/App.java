package Tanks;

import processing.core.PApplet;
import processing.core.PImage;
import processing.data.JSONArray;
import processing.data.JSONObject;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import java.io.*;
import java.util.*;

public class App extends PApplet {

    public static final int CELLSIZE = 32; //8;
    public static final int CELLHEIGHT = 32;

    public static final int CELLAVG = 32;
    public static final int TOPBAR = 0;
    public static int WIDTH = 864; //CELLSIZE*BOARD_WIDTH;
    public static int HEIGHT = 640; //BOARD_HEIGHT*CELLSIZE+TOPBAR;
    public static final int BOARD_WIDTH = WIDTH/CELLSIZE;
    public static final int BOARD_HEIGHT = 20;

    public static final int INITIAL_PARACHUTES = 1;

    public static final int FPS = 30;

    public String configPath;

    public static Random random = new Random();
	
	// Feel free to add any additional methods or attributes you want. Please put classes in different files.

    ArrayList<Level> levels = new ArrayList<>();

    HashSet<Character> keysPressed = new HashSet<>();

    int currentLevel = 0;
    char currentPlayerChar;
    Tank currentPlayer;
    boolean gameEnded = false;
    int gameEndedTimer = 0;

    public float gravity = -0.06f;

    HashMap<Character, Color> colourMapping = new HashMap<>();
    TreeMap<Character, Integer> scoreboard = new TreeMap<>();
    HashMap<Character, Integer> parachutes = new HashMap<>();
    public static final Comparator<Map.Entry<Character, Integer>> descendingScores = new Comparator<Map.Entry<Character, Integer>>() {
        @Override
        public int compare(Map.Entry<Character, Integer> o1, Map.Entry<Character, Integer> o2) {
            return Integer.compare(o2.getValue(), o1.getValue());
        }
    };
    PImage parachute;

    private int newTurnTimer = 0;

    public App() {
        this.configPath = "config.json";
    }

    /**
     * Initialise the setting of the window size.
     */
	@Override
    public void settings() {
        size(WIDTH, HEIGHT);
    }

    /**
     * Load all resources such as images. Initialise the elements such as the player, enemies and map elements.
     */
	@Override
    public void setup() {
        frameRate(FPS);

        // Load images during setup
		// Eg:
        //parachute = loadImage("src/main/resources/Tanks/parachute.png");

        JSONObject conf = loadJSONObject(configPath);
        JSONObject playerColors = conf.getJSONObject("player_colours");
        for (Object ko : playerColors.keys()) {
            String k = (String) ko;
            Color color = parseColor(playerColors.getString(k));
            colourMapping.put(k.charAt(0), color);
        }

        parachute = getImage("parachute.png");

        JSONArray levels = conf.getJSONArray("levels");
        for (int i4 = 0; i4 < levels.size(); i4++) {
            JSONObject lvl = (JSONObject) levels.get(i4);
            PImage background = getImage(lvl.getString("background"));

            Level level = new Level(background, parseColor(lvl.getString("foreground-colour")));
            level.setTreeSprite(getImage(lvl.getString("trees", "tree1.png")));

            this.levels.add(level);
            ArrayList<Tank> playerX = new ArrayList<>();
            ArrayList<Tank> cpuX = new ArrayList<>();
            float[] heightmap = level.getHeightmap();
            try {
                BufferedReader br = new BufferedReader(new FileReader(new File(lvl.getString("layout")))); //TODO - levels
                String line;
                int i = 0;
                while ((line = br.readLine()) != null) {
                    for (int i2 = 0; i2 < line.length(); i2++) {
                        char c = line.charAt(i2);
                        if (c == 'X') {
                            for (int i3 = 0; i3 < CELLSIZE; i3++) {
                                heightmap[i3+CELLSIZE*i2] = (BOARD_HEIGHT-i)*CELLHEIGHT;
                            }
                        } else if (c == 'T') {
                            level.addTree(CELLSIZE*i2+random.nextInt(10));
                        } else if ("ABCDEFGHI".contains(String.valueOf(c))) {
                            playerX.add(new Tank(i2*CELLSIZE, 0, true, c, level));
                        } else if (Character.isDigit(c)) {
                            cpuX.add(new Tank(i2*CELLSIZE, 0, false, c, level));
                        }
                    }
                    i++;
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }


            for (int c = 0; c < 2; c++) {
                float total = 0;
                for (int i2 = 0; i2 < CELLAVG; i2++) {
                    total += heightmap[i2];
                }
                for (int i = 0; i < heightmap.length; i++) {
                    float currentVal = heightmap[i];
                    heightmap[i] = total/CELLAVG;

                    if (i+CELLAVG < heightmap.length) {
                        total -= currentVal;
                        total += heightmap[i + CELLAVG];
                    }
                }
            }

            for (Tank in : playerX) {
                level.addTank(in.getChar(), in);
                in.setY(heightmap[(int)in.getX()]);
            }
            for (Tank in : cpuX) {
                level.addTank(in.getChar(), in);
                in.setY(heightmap[(int)in.getX()]);
            }
            for (Tank in : level.getTanks()) {
                System.out.println("Tank "+in.getChar()+": ("+in.getX()+", "+in.getY()+")");
            }

        }

        for (Tank t : this.getCurrentLevel().getTanks()) {
            scoreboard.put(t.getChar(), 0);
            parachutes.putIfAbsent(t.getChar(), App.INITIAL_PARACHUTES);
        }
        currentPlayerChar = this.getCurrentLevel().start();
        currentPlayer = this.getCurrentLevel().getTank(currentPlayerChar);


        getImage("fuel.png");
        getImage("wind.png");
        getImage("wind-1.png");
        System.out.println(App.HEIGHT+","+App.WIDTH); //640,864
        newTurnTimer = (int)(App.FPS*2.5);
    }

    /**
     * Receive key pressed signal from the keyboard.
     */
	@Override
    public void keyPressed(KeyEvent event){
        //System.out.println(event.getKey()+","+event.getKeyCode());
        if (keyCode == 32/* && this.getCurrentLevel().getMissles().size() == 0*/) {//space = 32
            this.getCurrentLevel().getMissles().add(currentPlayer.fireMissile());
            this.nextTurn();
        } else if (keyCode == 65) { //a = 65
            //save current map layout level
            try {
                int charwidth = 8; //App.CELLSIZE;
                int charheight = 20; //App.BOARD_HEIGHT;
                char[][] result = new char[charheight][App.WIDTH/charwidth+1];
                int h = App.HEIGHT-App.TOPBAR;
                BufferedWriter bw = new BufferedWriter(new FileWriter(new File("level" + System.currentTimeMillis() + ".txt")));
                float[] heightmap = this.getCurrentLevel().getHeightmap();
                for (int i = 0; i < App.CELLSIZE*App.BOARD_WIDTH; i+=charwidth) {
                    int y = (int)(charheight*(1-heightmap[i]/h));
                    System.out.print(y+" ");
                    int x = i/charwidth;
                    result[y][x] = 'X';
                }
                System.out.println();
                float lastval = charheight*(1-heightmap[heightmap.length-1]/h);
                result[(int)lastval][result[0].length-1] = 'X';
                for (int i = 0; i < result.length; i++) {
                    StringBuilder sb = new StringBuilder();
                    for (int i2 = 0; i2 < result[i].length; i2++) {
                        if (result[i][i2] == 0) {
                            sb.append(' ');
                        } else {
                            sb.append(result[i][i2]);
                        }
                    }
                    System.out.println(sb.toString());
                    bw.write(sb.toString());
                    bw.newLine();
                }
                bw.close();
                System.out.println("Saved level file successfully");
            } catch (IOException e) {
                System.out.println("Could not write file");
            }
        }
        //d = 68
        else if (keyCode == 87) { //w
            keysPressed.add('w');
        } else if (keyCode == 83) { //s
            keysPressed.add('s');
        }
    }

    /**
     * Receive key released signal from the keyboard.
     */
	@Override
    public void keyReleased(){
        if (keyCode == 87) { //w
            keysPressed.remove('w');
        } else if (keyCode == 83) { //s
            keysPressed.remove('s');
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        //TODO - powerups, like repair and extra fuel and teleport? - or maybe leave this as an extension


    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    /*@Override
    public void mouseDragged(MouseEvent e) {

    }*/

    /**
     * Draw all elements in the game by current frame.
     */
	@Override
    public void draw() {
        //this.stroke(255,23,120);
        //line(0,0,mouseX,mouseY);

        Level level = this.getCurrentLevel();

        level.draw(this);
        level.tick(this);
        /*if (this.currentPlayer == null) {
            this.nextTurn();
        }*/
        Color currentPlayerColour = colourMapping.get(this.currentPlayer.getChar());

        if (newTurnTimer >= 0) {
            newTurnTimer--;
            this.strokeWeight(2);
            this.stroke(0);
            this.line(currentPlayer.getX(), App.HEIGHT-currentPlayer.getY()-60, currentPlayer.getX(), App.HEIGHT-currentPlayer.getY()-120);
            this.line(currentPlayer.getX(), App.HEIGHT-currentPlayer.getY()-60, currentPlayer.getX()-10, App.HEIGHT-currentPlayer.getY()-80);
            this.line(currentPlayer.getX(), App.HEIGHT-currentPlayer.getY()-60, currentPlayer.getX()+10, App.HEIGHT-currentPlayer.getY()-80);
            this.strokeWeight(4);
        }

        //----------------------------------
        //display HUD:
        //----------------------------------
        this.image(getImage("fuel.png"), 160, 5, 25, 25);
        this.image(getImage("parachute.png"), 160, 32, 25, 25);

        this.textSize(16.0f);
        this.fill(0);
        this.text(String.format("%3d", Math.round(currentPlayer.getFuel())), 186, 25);
        this.text(String.format("%2d", Math.round(parachutes.get(currentPlayer.getChar()))), 186, 52);
        this.text("Health:", App.WIDTH-484, 25);
        this.text(String.format("%3d", Math.round(currentPlayer.getHealth())), App.WIDTH-272, 25);
        this.text("Player "+currentPlayer.getChar()+"'s turn", 20, 25);
        this.text(String.format("Power: %3d",Math.round(currentPlayer.getPower()*100/Tank.maxPower)), App.WIDTH-484, 50);
        this.stroke(0);
        this.fill(255);
        this.rect(App.WIDTH-424, 10, 150,20);

        this.noStroke();
        this.fill(currentPlayerColour.getRed(), currentPlayerColour.getGreen(), currentPlayerColour.getBlue());
        this.rect(App.WIDTH-424, 10, 150*(currentPlayer.getHealth()/Tank.maxHealth),20);

        this.stroke(128,128,128);
        this.fill(currentPlayerColour.getRed(), currentPlayerColour.getGreen(), currentPlayerColour.getBlue());
        this.rect(App.WIDTH-424, 10, 150*(currentPlayer.getPower()/Tank.maxPower),20);

        this.strokeWeight(1);
        this.stroke(255,0,0);
        this.line(App.WIDTH-424+150*(currentPlayer.getPower()/Tank.maxPower),35, App.WIDTH-424+150*(currentPlayer.getPower()/Tank.maxPower),5);
        this.strokeWeight(4);

        //----------------------------------
        //display scoreboard:
        //----------------------------------
        if (this.gameEnded) {
            this.textSize(24.0f);

            ArrayList<Map.Entry<Character, Integer>> orderedScores = new ArrayList<>(scoreboard.entrySet());
            orderedScores.sort(descendingScores);
            char winner = orderedScores.get(0).getKey();
            this.stroke(0);
            Color pcol = colourMapping.get(winner);
            this.fill(pcol.getRed(), pcol.getGreen(), pcol.getBlue());
            this.text("Player "+winner+" wins!", App.WIDTH/2-180, 120);

            this.fill(Math.min(255,pcol.getRed()+128), Math.min(255,pcol.getGreen()+128), Math.min(255,pcol.getBlue()+128), 200);
            this.rect(App.WIDTH/2-200, 150, 370, 40);
            this.rect(App.WIDTH/2-200, 190, 370, 30 * scoreboard.size());
            this.fill(0);
            this.text("Final Scores", App.WIDTH/2-180, 180);

            int i = 0;
            for (Map.Entry<Character, Integer> players : orderedScores) {
                if (i*App.FPS*0.7f >= gameEndedTimer) break;
                Character p = players.getKey();
                Color pColor = colourMapping.get(p);
                int scoreVal = players.getValue();

                this.fill(pColor.getRed(), pColor.getGreen(), pColor.getBlue());
                this.text(String.format("Player %c", p), App.WIDTH/2-180, 220 + 25 * i);
                this.fill(0);
                this.text(String.format("%10d", scoreVal), App.WIDTH/2+50, 220 + 25 * i);
                i++;
            }
            gameEndedTimer += 1;
        } else {
            this.noFill();
            this.stroke(0);
            this.rect(App.WIDTH - 150, 50, 140, 20);
            this.rect(App.WIDTH - 150, 70, 140, 20 * scoreboard.size());
            this.fill(0);
            this.text("Scores", App.WIDTH - 145, 66);

            int i = 0;
            for (Map.Entry<Character, Integer> players : scoreboard.entrySet()) {
                Character p = players.getKey();
                Color pColor = colourMapping.get(p);
                int scoreVal = players.getValue();

                this.fill(pColor.getRed(), pColor.getGreen(), pColor.getBlue());
                this.text(String.format("Player %c", p), App.WIDTH - 145, 86 + 20 * i);
                this.fill(0);
                this.text(String.format("%10d", scoreVal), App.WIDTH - 85, 86 + 20 * i);
                i++;
            }
        }
        //----------------------------------
        //----------------------------------

        if (this.currentPlayer.getHealth() <= 0) {
            nextTurn();
        }

        //up = 38
        //down = 40
        //left = 37
        //right = 39
        if (keyPressed) {
            if (keyCode == 38) { //up
                currentPlayer.changeAngle(0.05f);
            } else if (keyCode == 40) { //down
                currentPlayer.changeAngle(-0.05f);
            }
            if (keyCode == 37) {
                currentPlayer.move(-1f);
            }
            if (keyCode == 39) {
                currentPlayer.move(1f);
            }
        }
        if (keysPressed.contains('w')) {
            currentPlayer.changePower(0.06f);
        }
        if (keysPressed.contains('s')) {
            currentPlayer.changePower(-0.06f);
        }

        /*if (mousePressed) {
            if (mouseX >= 0 && mouseX < level.getHeightmap().length) {
                int yi = App.HEIGHT-mouseY;
                int minX = Math.min(mouseX, prevMouseX);
                int maxX = Math.max(mouseX, prevMouseX);
                int minY = Math.min(yi, prevMouseY);
                int maxY = Math.max(yi, prevMouseY);
                float step = (yi-prevMouseY)/((float)(maxX-minX));
                int start = (mouseY > yi) ? maxY : minY;

                int c = 0;
                for (int i = minX; i <= maxX; i++) {
                    level.getHeightmap()[i] = start+step*c;
                    c++;
                }

                prevMouseX = mouseX;
                prevMouseY = App.HEIGHT - mouseY;
            }
        } else {
            prevMouseX = 0;
            prevMouseY = 0;
        }*/
    }

    int prevMouseX = 0;
    int prevMouseY = 0;

    HashMap<String, PImage> imgCache = new HashMap<>();
    public PImage getImage(String filename) {
        PImage fromCache = imgCache.get(filename);
        if (fromCache == null) {
            fromCache = loadImage(this.getClass().getResource(filename).getPath().toLowerCase(Locale.ROOT));
            imgCache.put(filename, fromCache);
        }
        return fromCache;
    }

    /*public double distance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2-x1,2) + Math.pow(y2-y1,2));
    }*/

    public static Color parseColor(String val) {
        String[] cparts = val.split(",");
        if (cparts.length < 3) {
            System.out.println("Registered colour '"+val+"' as random");
            return new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255));
        }
        return new Color(Integer.parseInt(cparts[0]),
                Integer.parseInt(cparts[1]),
                Integer.parseInt(cparts[2]));
    }

    public Level getCurrentLevel() {
        if (currentLevel >= levels.size()) {
            return levels.get(levels.size()-1);
        }
        return levels.get(currentLevel);
    }

    public void nextTurn() {
        Character nextPlayer = this.getCurrentLevel().getNextPlayer();
        if (nextPlayer == null) {
            //level finished - go to next level
            if (nextLevel()) {
                //System.exit(0);
                this.gameEnded = true;
                this.gameEndedTimer = 0;
                return;
            }
            nextPlayer = this.getCurrentLevel().start();
        }

        this.getCurrentLevel().addWind(random.nextInt(11)-5);
        newTurnTimer = App.FPS*2;
        this.currentPlayerChar = nextPlayer;
        this.currentPlayer = this.getCurrentLevel().getTank(currentPlayerChar);
        if (this.currentPlayer == null) {
            System.out.println(this.currentPlayerChar);
        }
    }

    public boolean nextLevel() {
        this.currentLevel++;
        if (this.currentLevel >= this.levels.size()) {
            //game over
            return true;
        }
        return false;
    }

    public static void main(String[] args) {
        // Load Apple EAWT stubs first on Java 9+ (Apple removed these from the JDK).
        // Ensures our stub classes are visible before Processing reflects on them.
        try {
            Class.forName("com.apple.eawt.Application");
        } catch (ClassNotFoundException ignored) { }
        PApplet.main("Tanks.App");
    }

}
