package Project3_Jaruard;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class MainGame extends JFrame {
    private boolean finishGame = false;
    
    private MainApplication previousFrame;
    private MainGame currentFrame;
    private MainGame_GameOver nextFrame;

    private JPanel contentPane;
    private JLabel drawPane;

    private JLabel playerNameLabel;
    private JLabel scoreLabel;
    private JLabel livesLabel;

    private MyImageIcon backgroundImg;
    private MySoundEffect gameoverSound = new MySoundEffect(MyConstants.FILE_GAMEOVER);;
    private MySoundEffect shootSound = new MySoundEffect(MyConstants.FILE_LASER);
    private MySoundEffect hitSound = new MySoundEffect(MyConstants.FILE_HIT);

    private spaceshipLabel spaceshipLabel;
    
    private JPanel audioSettingsPanel;
    private MySoundEffect themeSound = new MySoundEffect(MyConstants.FILE_THEME);
    private JSlider volumeSlider ;
    private JRadioButton musicOn, musicOff;
    private JButton audioSettingsButton;

    private int framewidth = MyConstants.FRAMEWIDTH;
    private int frameheight = MyConstants.FRAMEHEIGHT;

    private int gameFrame_uplimit = 70;
    private int gameFrame_downlimit = 608;
    private int gameFrame_leftlimit = -120;
    private int gameFrame_rightlimit = 1330;
    
    private boolean isAudioEnabled = true;

    public Font setFont(int x) {
        return new Font("Arial", Font.PLAIN, x);
    }

    private String playerName, heart = "";
    private int lives;
    private int alienSpeed;
    private int score;
    private int alienspawnDuration; 
    private int alienAmount;
    private int alienAmountMax;

    private ArrayList<Thread> alien_Threads = new ArrayList<>();
    private ArrayList<Thread> alienmovement_Threads = new ArrayList<>();
    private ArrayList<Thread> bullet_Threads = new ArrayList<>();
    private ArrayList<Thread> bulletmovement_Threads = new ArrayList<>();
    private ArrayList<Thread> explode_Threads = new ArrayList<>();

    public MainGame() {
        initializeGame();
    }

    public MainGame(MainApplication m, String p, int l, int a, int am, float tv, float sv) {
        previousFrame = m;
        playerName = p;
        lives = l;
        alienSpeed = a;
        alienAmountMax=am;
        alienspawnDuration = MyConstants.ALIENSPAWNDURATION;
        score = 0;
        themeSound.setVolume(tv); 
        hitSound.setVolume(sv); 
        System.out.println("tv"+tv);
        System.out.println("sv"+sv);
        shootSound.setVolume(sv); 
        gameoverSound.setVolume(sv);
        initializeGame();
    }

    public void initializeGame() {
        setTitle("Main Game");
        setSize(framewidth, frameheight);
        setVisible(true);
        setResizable(false);
        setLocationRelativeTo(previousFrame);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        currentFrame = this;

        contentPane = (JPanel) getContentPane();
        AddComponents();

        if (lives > 0) {
            setalienThread();
        }

        addKeyListener(
                new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                switch (key) {
                    case KeyEvent.VK_SPACE -> {
                        if (lives > 0) {
                            spaceshipLabel.Shoot();
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        );
        
        addWindowListener(
            new WindowAdapter(){
                @Override public void windowClosing(WindowEvent e){
                    lives=0;
                    finishGame();
                }
            }
        );
        requestFocusInWindow(); 
    }

    public void AddComponents() {
        backgroundImg = new MyImageIcon(MyConstants.FILE_BG).resize(framewidth, frameheight);

        drawPane = new JLabel();
        drawPane.setBounds(0, 0, framewidth, frameheight);
        drawPane.setIcon(backgroundImg);
        drawPane.setLayout(null);

        spaceshipLabel = new spaceshipLabel(currentFrame);
        setspaceshipLabel(spaceshipLabel);
        drawPane.add(spaceshipLabel);

        playerNameLabel = new JLabel("NAME: " + playerName);
        scoreLabel = new JLabel("SCORE: " + score);
        for (int i = 1; i <= lives; i++) {
            heart += "♥";
        }
        livesLabel = new JLabel("LIVES: " + heart);

        playerNameLabel.setFont(setFont(20));
        scoreLabel.setFont(setFont(20));
        livesLabel.setFont(setFont(20));

        playerNameLabel.setForeground(Color.WHITE);
        scoreLabel.setForeground(Color.GREEN);
        livesLabel.setForeground(Color.RED);

        JPanel statPanel = new JPanel();
        statPanel.setBounds(0, 0, framewidth, 100);
        statPanel.setLayout(new GridBagLayout());
        statPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 100, 5, 100);

        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        statPanel.add(playerNameLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        statPanel.add(scoreLabel, gbc);

        gbc.gridx = 2;
        gbc.anchor = GridBagConstraints.EAST;
        statPanel.add(livesLabel, gbc);

        drawPane.add(statPanel);

        contentPane.add(drawPane, BorderLayout.CENTER);
        
        themeSound.playLoop();
        
        /*
        //Audio Setting Panel
        audioSettingsButton = new JButton("Audio Settings");
        audioSettingsButton.setBounds(10, 150, 150, 40);
        drawPane.add(audioSettingsButton);

        audioSettingsButton.addActionListener(e -> toggleMusicSettingsPanel());
        
        audioSettingsPanel = new JPanel();
        audioSettingsPanel.setLayout(new BoxLayout(audioSettingsPanel, BoxLayout.Y_AXIS));
        audioSettingsPanel.setBounds(10, 70, 200, 150); // Adjust the position and size as needed
        audioSettingsPanel.setOpaque(false);
        
        //Control Music
        musicOn = new JRadioButton("On");
        musicOff = new JRadioButton("Off");
        musicOn.setOpaque(false);
        musicOff.setOpaque(false);
        musicOn.setForeground(Color.WHITE);
        musicOff.setForeground(Color.WHITE);
        musicOn.setSelected(true);  // Default is Music On

        ButtonGroup musicGroup = new ButtonGroup();
        musicGroup.add(musicOn);
        musicGroup.add(musicOff);
        
        
        audioSettingsPanel.add(musicOn);
        audioSettingsPanel.add(musicOff);
        
        drawPane.add(audioSettingsPanel);
        audioSettingsPanel.setVisible(false);
        
        
        // Add Volume Slider
        volumeSlider = new JSlider(0, 100, 100); // Min: 0%, Max: 100%, Default: 100%
        volumeSlider.setPreferredSize(new Dimension(150, 20)); // Optional: Adjust size
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setMinorTickSpacing(5);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(false);
        volumeSlider.setOpaque(false);
        audioSettingsPanel.add(volumeSlider);
        
        validate();
        addControlListeners();
        */
    }
    
//    private void addControlListeners() {
//        musicOn.addActionListener(new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                if (musicOn.isSelected()) {
//                    themeSound.playLoop();
//                    isAudioEnabled = true;
//                }
//                requestFocusInWindow();
//            }
//        });
//
//        musicOff.addActionListener(new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                if (musicOff.isSelected()) {
//                    themeSound.stop();
//                    isAudioEnabled = false;
//                }
//                requestFocusInWindow();
//            }
//        });
//
//        /*
//        volumeSlider.addChangeListener(new ChangeListener() {
//            @Override
//            public void stateChanged(ChangeEvent e) {
//                if (themeSound != null && volumeSlider.getValueIsAdjusting()) {
//                    int sliderValue = volumeSlider.getValue(); // Slider value (0-100)
//                    float volumeLevel = (float) Math.log10(1 + 9 * (sliderValue / 100.0)); // Logarithmic scaling
//                    //System.out.println(volumeLevel);
//                    themeSound.setVolume(volumeLevel); // Adjust volume using mapped value
//                    bulletVolumeLevel = volumeLevel;
//                    hitVolumeLevel = volumeLevel;
//                    requestFocusInWindow();
//                }
//            }
//        });
//        */
//    }
    
    /*
    private void toggleMusicSettingsPanel() {
        boolean isVisible = audioSettingsPanel.isVisible();
        audioSettingsPanel.setVisible(!isVisible); // Toggle visibility
        drawPane.repaint(); // Repaint 
        requestFocusInWindow();
    }
    
    public float getBulletVolumeLevel() {
        return bulletVolumeLevel;
    }
    
    public float getHitVolumeLevel() {
        return hitVolumeLevel;
    }
    
    public boolean getIsAudio() {
        return isAudioEnabled;
    }
*/
    public void setalienThread() {
        Thread alienThread = new Thread() {
            @Override
            public void run() {
                while (!Thread.currentThread().isInterrupted()) {
                    //limit the amount of alien
                    if (alienAmount >= alienAmountMax) {
                        try {
                            Thread.sleep(1); 
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }  
                        continue;//skip the rest of the loop
                    }
                    
                    try {
                        Thread.sleep(alienspawnDuration);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        break;
                    }
                    
                    // Create alien
                    alienLabel alien = new alienLabel(currentFrame);
                    drawPane.add(alien);
                    
                    //spawn rate decrease over time
                        if (alienspawnDuration >=  2000) { alienspawnDuration -= 500;}
                        if (alienspawnDuration <= 2000 && alienspawnDuration >1000) { alienspawnDuration -= 50;}
                        if (alienspawnDuration <= 1000 && alienspawnDuration >500) { alienspawnDuration -= 10;}
                        //System.out.println("ALIEN SPAWN DURATION " +alienspawnDuration+"\n");
                    
                    
                    //thread that control movement of alien
                    Thread alienMovementThread = new Thread() {
                        @Override
                        public void run() {
                            while (lives > 0) {
                                alien.move();
                                alien.checkCollision();
                                try {
                                    Thread.sleep(alienSpeed); // control speed of the alien
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    };
                    alienMovementThread.start();
                    alienmovement_Threads.add(alienMovementThread);
                    
                }
            }
        };
        alien_Threads.add(alienThread);
        alienThread.start(); // Start the alien spawning thread
    }
    
    

    synchronized public void updateLives(int hp) {
        lives += hp;
        heart = "";
        for (int i = 1; i <= lives; i++) {
            heart += "♥";
        }
        livesLabel.setText("LIVES: " + heart);
            
        if (lives <= 0) {
            if(!finishGame){ 
                finishGame=true;
                spaceshipLabel.setIcon(null);
                finishGame();
            }
        } 
    }

    synchronized public void updateScore(int points) {
        score += points;
        scoreLabel.setText("SCORE: " + score); // Update the score label
    }

    synchronized public void updatealienAmount(int a){ //check the amount of alien --> too much alien = lag
        alienAmount+=a;
        /*
        if(a==1)System.out.println("(+1)\n");
        if(a==-1)System.out.println("(-1)\n");
        System.out.println("ALIEN AMOUNT "+alienAmount);
        */
    }
        
    public JLabel getdrawPane() {
        return drawPane;
    }

    public int getLives() {
        return lives;
    }
    
    public MySoundEffect gethitSound(){
        return hitSound;
    }
    
    public MySoundEffect getshootSound(){
        return shootSound;
    }
    
    public void setspaceshipLabel(spaceshipLabel s) {
        spaceshipLabel = s;
    }

    public spaceshipLabel getspaceshipLabel() {
        return spaceshipLabel;
    }

    public int getgameFrame_uplimit() {
        return gameFrame_uplimit;
    }

    public int getgameFrame_downlimit() {
        return gameFrame_downlimit;
    }

    public int getgameFrame_leftlimit() {
        return gameFrame_leftlimit;
    }

    public int getgameFrame_rightlimit() {
        return gameFrame_rightlimit;
    }
    
    public void setbullet_Threads(ArrayList<Thread> bt){
        bullet_Threads = bt;
    }
    
    public void setbulletmovement_Threads(ArrayList<Thread> bmt){
        bulletmovement_Threads = bmt;
    }
    
    public void setexplode_Threads(ArrayList<Thread> et){
        explode_Threads = et;
    }
    
    public void finishGame() {
        gameoverSound.playOnce();
        nextFrame = new MainGame_GameOver(currentFrame,score);
        currentFrame.setEnabled(false);
        themeSound.stop();
        
        /*
        int option = JOptionPane.showConfirmDialog(
            currentFrame, 
            "Game Over!\n Final Score: " + score + "\n Would you like to return to the main menu or exit?",
            "Game Over", 
            JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            previousFrame.setVisible(true); 
            currentFrame.setVisible(false);
        }
        
        else if (option == JOptionPane.NO_OPTION) {
            System.exit(0);  
        }  
        */
           
        for (Thread thread : alien_Threads) {
            thread.interrupt();
        }
        
        for (Thread thread : alienmovement_Threads){
            thread.interrupt();
        }
        
        for (Thread thread : bullet_Threads){
            thread.interrupt();
        }
        
        for (Thread thread : bulletmovement_Threads){
            thread.interrupt();
        }
        
        for (Thread thread : explode_Threads){
            thread.interrupt();
        }
    }
}

class alienLabel extends JLabel {

    private MainGame parentFrame;
    private JLabel drawPane;
    private spaceshipLabel spaceshipLabel;
    private MyImageIcon alienImg, explodeImg;

    private MySoundEffect hitSound;
    
    private int width = MyConstants.ALIENWIDTH;
    private int height = MyConstants.ALIENHEIGHT;

    private int curX, curY;

    private int gameFrame_uplimit;
    private int gameFrame_downlimit;
    private int gameFrame_leftlimit;
    private int gameFrame_rightlimit;
    
    private ArrayList<Thread> explode_Threads = new ArrayList<>();

    private boolean getHit = false;

    public alienLabel(MainGame pf) {
        parentFrame = pf;
        parentFrame.updatealienAmount(1);
        spaceshipLabel = parentFrame.getspaceshipLabel();
        
        drawPane = parentFrame.getdrawPane();
        gameFrame_uplimit = parentFrame.getgameFrame_uplimit();
        gameFrame_downlimit = parentFrame.getgameFrame_downlimit();
        gameFrame_leftlimit = parentFrame.getgameFrame_leftlimit();
        gameFrame_rightlimit = parentFrame.getgameFrame_rightlimit();

        alienImg = new MyImageIcon(MyConstants.FILE_ALIEN).resize(width, height);
        explodeImg = new MyImageIcon(MyConstants.FILE_EXPLODE).resize(width, height);
        
        curX = gameFrame_rightlimit;
        
        Random rand = new Random();
        curY = rand.nextInt(gameFrame_downlimit - gameFrame_uplimit) + gameFrame_uplimit; //randomly spawn between uplimit to downlimit

        setIcon(alienImg);
        setBounds(curX, curY, width, height);
    }

    public void move() {
        curX -= 5;
        setLocation(curX, curY);
        
        //if the alien go to the left side, it will come back from the right side
        if (curX < gameFrame_leftlimit) {
            if(this.getIcon().equals(alienImg)){
                Random rand = new Random();
                curX = gameFrame_rightlimit;
                curY = rand.nextInt(gameFrame_downlimit - gameFrame_uplimit) + gameFrame_uplimit;
                setLocation(curX, curY);
            }
        }
    }

    public void checkCollision() {
        Rectangle spaceshipBounds = spaceshipLabel.getHitbox();
        Rectangle alienBounds = getBounds();

        //check collision with alien
        if (spaceshipBounds.intersects(alienBounds)) {//a condition that 1 alien can only collision 1 time
            if (!getHit) {
                getHit = true;
                playHitSound();
                setIcon(explodeImg);
                parentFrame.updateLives(-1);
                parentFrame.updatealienAmount(-1);
                explode();
            }
        }

        //check collision with bullet
        for (Component comp : drawPane.getComponents()) {
            if (comp instanceof Bullet) {
                Bullet bullet = (Bullet) comp;
                boolean bulletHit = bullet.getBulletHit();
                if (getBounds().intersects(bullet.getBounds())) {
                    if (!bulletHit && !getHit) {
                        getHit = true;
                        bulletHit = true;
                        playHitSound();
                        parentFrame.updateScore(100);
                        parentFrame.updatealienAmount(-1);
                        drawPane.remove(bullet);
                        drawPane.repaint();

                        explode();
                    }
                }
            }
        }
    }

    public void explode() {
        setIcon(explodeImg);
        Thread explodeThread = new Thread(){
            @Override
            public void run(){
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    drawPane.remove(alienLabel.this);
                    drawPane.repaint();
                }   
            }
        };
        explodeThread.start();
        explode_Threads.add(explodeThread);
        parentFrame.setexplode_Threads(explode_Threads);
    }
    

    public MyImageIcon getexplodeImg() {
        return explodeImg;
    }
    
    
    public void playHitSound() { 
        /*
        if(parentFrame.getIsAudio()){
            if(parentFrame.getBulletVolumeLevel() == 0){
                hitSound.playOnce(); 
            }else{
                hitSound.setVolume(parentFrame.getBulletVolumeLevel());
                hitSound.playOnce(); 
            } 
        }
        */
            //hitSound.setVolume(parentFrame.getBulletVolumeLevel());
            hitSound=parentFrame.gethitSound();
            hitSound.playOnce();        
    }
}

class spaceshipLabel extends JLabel {

    private MainGame parentFrame;
    private MyImageIcon spaceshipImg;
    private MySoundEffect shootSound;
            
    private int width = MyConstants.SPACESHIPWIDTH;
    private int height = MyConstants.SPACESHIPHEIGHT;

    private int frameheight = MyConstants.FRAMEHEIGHT;
    private int curY = frameheight / 2;
    private int curX = 150;

    private int gameFrame_uplimit;
    private int gameFrame_downlimit;
    private int gameFrame_leftlimit;
    private int gameFrame_rightlimit;

    //private int speed = 20;
    //private boolean up = true, move = false;

    private final int shotDuration = MyConstants.BLUEBULLETDURATION;
    private boolean canShoot = true;
    
    private ArrayList<Thread> bullet_Threads = new ArrayList<>();
    private ArrayList<Thread> bulletmovement_Threads = new ArrayList<>();

    public spaceshipLabel(MainGame pf) {
        parentFrame = pf;
               
        gameFrame_uplimit = parentFrame.getgameFrame_uplimit();
        gameFrame_downlimit = parentFrame.getgameFrame_downlimit();
        gameFrame_leftlimit = parentFrame.getgameFrame_leftlimit();
        gameFrame_rightlimit = parentFrame.getgameFrame_rightlimit();

        spaceshipImg = new MyImageIcon(MyConstants.FILE_SPACESHIP).resize(width, height);
        setIcon(spaceshipImg);
        setBounds(curX, curY, width, height);

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (parentFrame.getLives() > 0) {
                    //curX += e.getX() - 110;
                    curY += e.getY() - 30;
                    updateLocation();
                    setLocation(curX, curY);
                }
            }
        });
        /*
        //check spaceship position(?)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                System.out.println("Spaceship position: X = " + curX + ", Y = " + curY);
            }
        });
        */
    }

    public void updateLocation() {
        if (curY < gameFrame_uplimit) {
            curY = gameFrame_uplimit;
        }
        if (curY > gameFrame_downlimit) {
            curY = gameFrame_downlimit;
        }
    }

    public Rectangle getHitbox() {
        int hitboxWidth = width / 4;
        int hitboxHeight = height / 5;

        return new Rectangle(curX + 2 * (width - hitboxWidth) / 3, curY + (height - hitboxHeight) / 2, hitboxWidth, hitboxHeight);
        //(horizontal, vertical [distance from top left of rectangle] , width, height)
    }

    public void Shoot() {
        if (canShoot) {
            canShoot = false;

            int bulletStartX = curX + width;
            int bulletStartY = curY;

            Bullet bullet = new Bullet(parentFrame, bulletStartX, bulletStartY);
            bullet.playShootSound();
            // Thread to handle bullet movement
            Thread bulletThread = new Thread() {
                @Override
                public void run() { 
                    while (!Thread.currentThread().isInterrupted()) {
                        while (bullet.curX <= parentFrame.getgameFrame_rightlimit()) {
                            bullet.move();
                            try {
                                Thread.sleep(bullet.getSpeed());  // Control the speed of the bullet
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        try {
                            //Have to put it here, or else lag , i dont know why either
                            Thread.sleep(shotDuration);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            };
            bulletThread.start();
            bullet_Threads.add(bulletThread);
            parentFrame.setbullet_Threads(bullet_Threads);

            //Control duration between each shot
            Thread bulletmovementThread = new Thread() {
                @Override
                public void run() {
                    try {
                        bullet.playShootSound();
                        Thread.sleep(shotDuration);
                        canShoot = true;
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            };
            
            bulletmovementThread.start();
            bulletmovement_Threads.add(bulletThread);
            parentFrame.setbulletmovement_Threads(bulletmovement_Threads);
        }
    }
}

class Bullet extends JLabel {

    private MainGame parentFrame;
    private JLabel drawPane;

    private MyImageIcon bulletImg;
    private MySoundEffect shootSound;
    
    public int curX, curY;
    private int width = MyConstants.BLUEBULLETWIDTH;
    private int height = MyConstants.BLUEBULLETHEIGHT;
    private int speed = MyConstants.BLUEBULLETSPEED;

    private boolean bulletHit = false;

    public Bullet(MainGame pf, int startX, int startY) {
        parentFrame = pf;
        drawPane = parentFrame.getdrawPane();
        
        bulletImg = new MyImageIcon(MyConstants.FILE_BLUE_BULLET).resize(width, height);
        setIcon(bulletImg);

        //Initial position from spaceship
        curX = startX;
        curY = startY;
        setBounds(curX, curY, width, height);

        drawPane.add(this);
    }

    public void move() {
        if (parentFrame.getLives() > 0) {
            curX += 3;
            setLocation(curX, curY);

            //Remove the bullet when it go off-screen
            if (curX > parentFrame.getgameFrame_rightlimit()) {
                drawPane.remove(this);
                drawPane.repaint();
            }
        }
    }
    
    public void playShootSound() { 
        /*
        if(parentFrame.getIsAudio()){
            if(parentFrame.getBulletVolumeLevel() == 0){
                shootSound.playOnce(); 
            }else{
                shootSound.setVolume(parentFrame.getBulletVolumeLevel());
                shootSound.playOnce(); 
            }
        }
        */
            //shootSound.setVolume(parentFrame.getBulletVolumeLevel());
            shootSound = parentFrame.getshootSound();
            shootSound.playOnce();
    }

    public int getSpeed() {
        return speed;
    }

    public Rectangle getBounds() {
        return new Rectangle(curX, curY, width, height);
    }

    public boolean getBulletHit() {
        return bulletHit;
    }
}
