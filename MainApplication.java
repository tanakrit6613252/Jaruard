/*
    Tanakrit Butsrimuang    6613252
    Pasin Kongpredanan      6613261
    Paiboon Todsaponpaisarn 6613265
    Withiwat Uttamathanin   6613271
*/
package Project3_Jaruard;
    
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import javax.swing.*;
    
public class MainApplication extends JFrame{
    private MainApplication currentFrame;
            
    private JPanel          contentPane;
    private JLabel          drawPane;
    private JLabel          gameName,nameLabel;
    private JTextField      nameField;
    private JButton         howtoplayButton, settingsButton, creditsButton, startgameButton; 
    private MyImageIcon     backgroundImg;   
    
    private int framewidth  = MyConstants.FRAMEWIDTH;
    private int frameheight = MyConstants.FRAMEHEIGHT;
    
    private static boolean isSetting = false;
    private static String playerName;
    private static int lives;
    private static int alienSpeed;
    private static int alienamountMax;
    private static float themesoundVolumeLevel=0.5f;
    private static float sfxVolumeLevel=0.5f;
    private static float mainVolumeLevel=0.5f;
    
    private MySoundEffect mainSound = new MySoundEffect(MyConstants.FILE_THEME2);
    
    private Font customFont;
   
    //next frame
    MainGame mFrame;
    Setting  sFrame;
    
    public Dimension setbuttonSize(int x, int y)    {return new Dimension(x, y);}
    public Font setFont(int x)                      {return new Font("Arial", Font.PLAIN, x);}
    
    public static void main(String[] args) throws FontFormatException, IOException {
        new MainApplication();
        //new MainGame();
        //new Setting();
        //new MainGame_GameOver();
    }
    
    public MainApplication() throws FontFormatException, IOException{
        setTitle("JARUARD");
        setSize(framewidth,frameheight);
        setVisible(true);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation( WindowConstants.DO_NOTHING_ON_CLOSE ); 
        
        currentFrame=this;
        
        addWindowListener(
            new WindowAdapter(){
                @Override public void windowClosing(WindowEvent e){
                    int choice = JOptionPane.showConfirmDialog(currentFrame, 
                        "Are you sure you want to proceed and close the game?     ", 
                        "Confirm Exit", 
                        JOptionPane.YES_NO_OPTION);
                    
                    if(choice == JOptionPane.YES_OPTION) { System.exit(0); } 
                }
            }
        );
        contentPane = (JPanel)getContentPane();
        AddComponents();
    }
    
    public void AddComponents() throws FontFormatException, IOException {
        
        //background
        backgroundImg = new MyImageIcon(MyConstants.FILE_BG).resize(framewidth, frameheight);
        drawPane = new JLabel();
        drawPane.setIcon(backgroundImg);
        drawPane.setLayout(new BorderLayout());
        
        customFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/main/java/Project3_Jaruard/resources/f1.ttf"));
        customFont = customFont.deriveFont(100f);
        gameName  = new JLabel("Jaruard");
        gameName.setFont(setFont(1000));
        gameName.setFont(customFont);
        gameName.setForeground(Color.WHITE);

        nameLabel = new JLabel("ENTER NAME");
        nameLabel.setFont(setFont(15));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(setFont(15));
        nameField = new JTextField(18);
        nameField.setText(playerName);
        

        setmainsoundVolumeLevel(mainVolumeLevel);
        mainSound.playLoop();
        
        howtoplayButton = new JButton("How to Play");
        howtoplayButton.setPreferredSize(setbuttonSize(200,30));
        howtoplayButton.addActionListener(
            new ActionListener(){
                @Override public void actionPerformed(ActionEvent e){
                   JOptionPane.showMessageDialog(currentFrame, 
                    "Objective:\n"
                    + "• Destroy the aliens by shooting them with your spaceship's bullets.\n"
                    + "• If an alien touches your spaceship, you'll lose a life.\n"
                    + "• Earn points for each alien you destroy.\n\n"
                    + "1. Move your spaceship:\n"
                    + "• Use your mouse to drag your spaceship up and down on the screen.\n\n"
                    + "2. Shoot bullets:\n"
                    + "• Press or hold the \"spacebar\" to fire a bullet from your spaceship.\n\n"
                    + "3. Aliens:\n"
                    + "• Aliens will randomly spawn and move from right to left across the screen.\n"
                    + "• If any alien escapes off the left side of the screen, it will reappear from the right side.            \n"
                    + "  So, always shoot aliens as much as you can to avoid getting overwhelmed!\n\n"
                    + "4. If you run out of lives, it's Game Over! Make sure to stay alive as long as you can.\n\n"
                    + "5. Once the game starts, there is no pausing. Be ready and stay alert!\n",                 
                    "How to Play", 
                    JOptionPane.INFORMATION_MESSAGE);
                }
            }
        );
        
        settingsButton = new JButton("Settings");
        settingsButton.setPreferredSize(setbuttonSize(200,30));
        settingsButton.addActionListener(
            new ActionListener(){
                @Override public void actionPerformed(ActionEvent e){
                    isSetting=true;
                    currentFrame.setEnabled(false);
                        sFrame = new Setting(currentFrame);
                        sFrame.setLocationRelativeTo(currentFrame);
                        sFrame.setVisible(true);
                }
            }
        ); 
        
        creditsButton = new JButton("Credits");
        creditsButton.setPreferredSize(setbuttonSize(200,30));
        creditsButton.addActionListener(
            new ActionListener(){
                @Override public void actionPerformed(ActionEvent e){
                   JOptionPane.showMessageDialog(currentFrame, 
                    "6613252 Tanakrit Butsrimuang     \n"+
                    "6613261 Pasin Kongpredanan       \n" +
                    "6613265 Paiboon Todsaponpaisarn        \n" +
                    "6613271 Withiwat Uttamathanin    \n",
                    
                    "Credits",
                    JOptionPane.INFORMATION_MESSAGE);
                }
            }
        );

        startgameButton = new JButton("Start Game");
        startgameButton.setPreferredSize(setbuttonSize(400,60));
        startgameButton.addActionListener(new ActionListener(){
                @Override public void actionPerformed(ActionEvent e){
                    playerName = nameField.getText().trim();
                    if(playerName.isEmpty()){
                        JOptionPane.showMessageDialog(currentFrame,
                                "Please enter your name to start the game!", 
                                "Name Required", 
                                JOptionPane.WARNING_MESSAGE);
                    }
                    else{
                        if(!isSetting){
                                lives=3;
                                alienSpeed=MyConstants.ALIENSPEED_NORMAL;
                                alienamountMax=MyConstants.ALIENTSPEED_NORMAL_AMOUNTMAX;
                        }
                        if(mFrame!=null)mFrame.dispose();
                        mFrame = new MainGame(currentFrame,playerName,lives,alienSpeed,alienamountMax,themesoundVolumeLevel,sfxVolumeLevel);
                        currentFrame.dispose();
                        mainSound.stop();
                    }
                    
                }
            }
        );
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setOpaque(false);
        
            GridBagConstraints gbc = new GridBagConstraints(); //gbc.gridx gbc.gridy

            gbc.insets = new Insets(0, 0, 50, 0); // (top, left, bottom, right) space
            gbc.gridy = 0;
            centerPanel.add(gameName, gbc);

            gbc.insets = new Insets(0, 0, 0, 0); 
            gbc.gridy = 1;

            centerPanel.add(nameLabel, gbc);

            gbc.insets = new Insets(0, 0, 30, 0);
            gbc.gridy = 2;
            centerPanel.add(nameField, gbc);

            gbc.insets = new Insets(0, 0, 20, 0);
            gbc.gridy = 3;
            centerPanel.add(howtoplayButton, gbc);

            gbc.gridy = 4;
            centerPanel.add(settingsButton, gbc);

            gbc.gridy = 5;
            centerPanel.add(creditsButton, gbc);

            gbc.insets = new Insets(0, 0, 60, 0);
            gbc.gridy = 6;
            centerPanel.add(startgameButton, gbc);

        drawPane.add(centerPanel);
        contentPane.add(drawPane);
        validate(); 
    }
    
    
    public void setLives(int l)           {lives = l;}
    public void setalienSpeed(int a)      {alienSpeed = a;}
    public void setalienamountMax(int am) {alienamountMax = am; }
    public void setthemesoundVolumeLevel(float tv)  {themesoundVolumeLevel=tv;}
    public void setmainsoundVolumeLevel(float mv)  {
        mainVolumeLevel = mv;
        mainSound.setVolume(mv);
    }
    public void setsfxVolumeLevel(float sv)         {sfxVolumeLevel=sv;}
}
