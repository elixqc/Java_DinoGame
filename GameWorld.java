import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

public class GameWorld extends World {
    public static int groundY = 360;
    private int spawnTimer = 0;
    private int spawnInterval = 90;
    private int gameSpeed = 4;
    private ScoreBoard scoreBoard;
    private boolean running = false;
    private boolean gameOver = false;
    private Dino dino;
    private Ground ground1, ground2;

    public GameWorld() {    
        super(800, 400, 1, false);
        prepare();
    }

    private void prepare() {
        // ✅ Background
        GreenfootImage bg;
        try {
            bg = new GreenfootImage("bg.png");
            bg.scale(getWidth(), getHeight());
            setBackground(bg);
        } catch (Exception e) {
            GreenfootImage plain = new GreenfootImage(800, 400);
            plain.setColor(new Color(135, 206, 235));
            plain.fill();
            setBackground(plain);
        }

        // ✅ Ground setup
        ground1 = new Ground();
        ground2 = new Ground();
        int groundHeight = ground1.getImage().getHeight();

        addObject(ground1, getWidth() / 2, groundY + (groundHeight / 2));
        addObject(ground2, getWidth() + (getWidth() / 2), groundY + (groundHeight / 2));

        // ✅ Dino
        dino = new Dino();
        addObject(dino, 100, groundY - (dino.getImage().getHeight() / 2));

        // ✅ Scoreboard
        scoreBoard = new ScoreBoard();
        addObject(scoreBoard, 70, 30);

        // ✅ Start text
        StartText start = new StartText();
        addObject(start, getWidth() / 2, getHeight() / 2 - 30);
    }

    public void act() {
        // Handle restart input after game over
        if (gameOver) {
            if (Greenfoot.isKeyDown("r")) {
                Greenfoot.setWorld(new GameWorld());
            }
            return;
        }

        // Game not started yet
        if (!running) {
            if (Greenfoot.isKeyDown("space") || Greenfoot.mouseClicked(null)) {
                running = true;
                removeObjects(getObjects(StartText.class));
            } else return;
        }

        // ✅ Score update
        scoreBoard.addScore(1);

        // ✅ Difficulty scaling
        int s = scoreBoard.getScore();
        if (s % 500 == 0 && s != 0) {
            gameSpeed++;
            if (spawnInterval > 40) spawnInterval -= 5;
        }

        // ✅ Obstacle spawning
        spawnTimer++;
        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0;
            Obstacle o = new Obstacle(gameSpeed);
            int y = groundY - (o.getImage().getHeight() / 2) + 4;
            addObject(o, getWidth() + o.getImage().getWidth() / 2, y);
        }

        // ✅ Ground scrolling
        ground1.scroll(gameSpeed);
        ground2.scroll(gameSpeed);

        // ✅ Reposition ground
        if (ground1.getX() + ground1.getImage().getWidth() / 2 <= 0)
            ground1.setLocation(ground2.getX() + ground2.getImage().getWidth(), ground1.getY());
        if (ground2.getX() + ground2.getImage().getWidth() / 2 <= 0)
            ground2.setLocation(ground1.getX() + ground1.getImage().getWidth(), ground2.getY());

        // ✅ Collision check
        if (dino.isHit()) {
            showGameOver();
        }
    }

    private void showGameOver() {
        addObject(new GameOver(scoreBoard.getScore()), getWidth() / 2, getHeight() / 2);
        gameOver = true;  // instead of stopping the world
    }
}
