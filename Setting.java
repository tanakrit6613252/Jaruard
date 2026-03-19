
package Project3_Jaruard;
    
    import java.awt.*;
    import java.awt.event.*;
    import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
    
public class Setting extends JFrame{
    private Setting currentFrame;
            
    private JPanel          contentPane;
    private JLabel          drawPane;
    
    private static boolean isSetting=false;
    private static int settingRound=1;
    private static JComboBox       combo; 
    private static int comboIndex;
    private static JRadioButton    []Rb;
    private static int RbIndex;
    
    private ButtonGroup       bgroup;
    private MyImageIcon     backgroundImg;
    private static JSlider         musicSlider;
        private static int musicsliderValue;
    private static JSlider         sfxSlider;
        private static int sfxsliderValue;
    private JButton         muteButton;
    private boolean         isMuted = false;    
    
    private int lives;
    private int alienSpeed;
    private int alienamountMax;
    
    private static float themesoundVolumeLevel;
    private static float sfxVolumeLevel;
    private static float mainVolumeLevel;
    
    private int framewidth  = MyConstants.FRAMEWIDTH;
    private int frameheight = MyConstants.FRAMEHEIGHT;
    
    MainApplication previousFrame;
    
    public Dimension setbuttonSize(int x, int y)    {return new Dimension(x, y);}
    public Font setFont(int x)                      {return new Font("Arial", Font.PLAIN, x);}
    
    public Setting(){
        initializeSetting();
    }
    
    public Setting(MainApplication pf){
        previousFrame = pf;
        initializeSetting();
    }
    
    public void initializeSetting(){
        setTitle("Setting");
        setSize(framewidth/2,frameheight-30);
        setVisible(true);
        setResizable(false);
        setLocationRelativeTo(previousFrame);
        
        currentFrame=this;
        
        addWindowListener(new WindowAdapter(){
                @Override public void windowClosing(WindowEvent e){
                    settingRound+=1;
                    musicsliderValue = musicSlider.getValue();
                    sfxsliderValue = sfxSlider.getValue();
                    comboIndex=combo.getSelectedIndex();
                        switch(comboIndex){
                            case 0 -> {
                                alienSpeed = MyConstants.ALIENSPEED_SUPERSLOW; 
                                alienamountMax = MyConstants.ALIENTSPEED_SUPERSLOW_AMOUNTMAX;
                            }
                            case 1 -> {
                                alienSpeed = MyConstants.ALIENSPEED_SLOW; 
                                alienamountMax = MyConstants.ALIENTSPEED_SLOW_AMOUNTMAX;
                            }
                            case 2 -> {
                                alienSpeed = MyConstants.ALIENSPEED_NORMAL; 
                                alienamountMax = MyConstants.ALIENTSPEED_NORMAL_AMOUNTMAX;
                            }
                            case 3 -> {
                                alienSpeed = MyConstants.ALIENSPEED_FAST; 
                                alienamountMax = MyConstants.ALIENTSPEED_FAST_AMOUNTMAX;
                            }
                            case 4 -> {
                                alienSpeed = MyConstants.ALIENSPEED_SUPERFAST; 
                                alienamountMax = MyConstants.ALIENTSPEED_SUPERFAST_AMOUNTMAX;
                            }
                        }
                    for (int i = 0; i < Rb.length; i++) {
                        if (Rb[i].isSelected()) 
                        {
                            RbIndex=i;
                            lives=i+1;
                        }
                    }
                    
                    previousFrame.setEnabled(true);
                    previousFrame.setalienSpeed(alienSpeed);
                    previousFrame.setalienamountMax(alienamountMax);
                    previousFrame.setLives(lives);
                    previousFrame.setthemesoundVolumeLevel(themesoundVolumeLevel);
                    System.out.println("theme : "+themesoundVolumeLevel);
                    previousFrame.setsfxVolumeLevel(sfxVolumeLevel);
                    System.out.println("Sfx : "+sfxVolumeLevel);
                }
            }
        );
        contentPane = (JPanel)getContentPane();
        AddComponents();
    }
    
    public void AddComponents() {
        //background
        backgroundImg = new MyImageIcon(MyConstants.FILE_BG).resize(framewidth, frameheight);
        drawPane = new JLabel();
        drawPane.setIcon(backgroundImg);
        drawPane.setLayout(new BorderLayout());
        
        JLabel alienspeedLabel = new JLabel("ALIEN SPEED");
        alienspeedLabel.setFont(setFont(20));
        alienspeedLabel.setForeground(Color.WHITE);
        
        String[] alienSpeed = {"SUPER SLOW", "SLOW", "NORMAL", "FAST", "SUPER FAST"};
        combo = new JComboBox(alienSpeed);
        
        JLabel livesLabel = new JLabel("LIVES");
        livesLabel.setFont(setFont(20));
        livesLabel.setForeground(Color.WHITE);
        
        Rb = new JRadioButton[5];
        bgroup = new ButtonGroup();      
        Rb[0] = new JRadioButton("1");
        Rb[1] = new JRadioButton("2"); 
        Rb[2] = new JRadioButton("3");
        Rb[3] = new JRadioButton("4");
        Rb[4] = new JRadioButton("5");
   
        bgroup.add(Rb[0]);
        bgroup.add(Rb[1]);
        bgroup.add(Rb[2]);
        bgroup.add(Rb[3]);
        bgroup.add(Rb[4]);
        
        JLabel MusicLabel = new JLabel("MUSIC");
        MusicLabel.setFont(setFont(20));
        MusicLabel.setForeground(Color.WHITE);
        musicSlider = new JSlider(0, 100, 50); 
            musicSlider.addChangeListener(new ChangeListener() {
                @Override
                public void stateChanged(ChangeEvent e) {
                    int musicsliderValue = musicSlider.getValue();
                    float volumeLevel = (float)(musicsliderValue / 100.0);

                    if (!musicSlider.getValueIsAdjusting()) {
                        themesoundVolumeLevel = volumeLevel;
                        mainVolumeLevel = volumeLevel;
                        previousFrame.setmainsoundVolumeLevel(mainVolumeLevel);
                    }
                }
            });

        JLabel sfxLabel = new JLabel("SFX");
        sfxLabel.setFont(setFont(20));
        sfxLabel.setForeground(Color.WHITE);
        sfxSlider = new JSlider(0, 100, 50); 
        
            sfxSlider.addChangeListener(new ChangeListener() {
                @Override
                public void stateChanged(ChangeEvent e) {
                    int sfxsliderValue = sfxSlider.getValue();// Slider value (0-100)
                    float volumeLevel = (float)(sfxsliderValue / 100.0);
                    
                    if (!sfxSlider.getValueIsAdjusting()) {
                        sfxVolumeLevel = volumeLevel;
                    }
                }
            });
        
        combo.setSelectedIndex(comboIndex);
        Rb[RbIndex].setSelected(true);
        
        if(!isSetting){
            isSetting=true;
            combo.setSelectedIndex(2);
            Rb[2].setSelected(true);
        }
        
        musicSlider.setValue(musicsliderValue);
        sfxSlider.setValue(sfxsliderValue);
            
        if(settingRound==1){
            musicSlider.setValue(50);
            sfxSlider.setValue(50);
        }
        
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        
        
            GridBagConstraints gbc = new GridBagConstraints(); 

            gbc.insets = new Insets(0, 0, 0, 0); // (top, left, bottom, right) space
            gbc.gridy = 0;
            centerPanel.add(alienspeedLabel, gbc);
            
            gbc.insets = new Insets(0, 0, 30, 0);
            gbc.gridy = 1;
            centerPanel.add(combo, gbc);
            
            gbc.insets = new Insets(0, 0, 0, 0);
            gbc.gridy = 2;
            centerPanel.add(livesLabel, gbc);
            
            gbc.gridy = 3;
            centerPanel.add(Rb[0], gbc);
            
            gbc.gridy = 4;
            centerPanel.add(Rb[1], gbc);
            
            gbc.gridy = 5;
            centerPanel.add(Rb[2], gbc);
            
            gbc.gridy = 6;
            centerPanel.add(Rb[3], gbc);
            
            gbc.insets = new Insets(0, 0, 30, 0);
            gbc.gridy = 7;
            centerPanel.add(Rb[4], gbc);
            
            gbc.insets = new Insets(0, 0, 0, 0);
            gbc.gridy = 8; // Adjust according to layout
            centerPanel.add(MusicLabel, gbc);
            
            gbc.insets = new Insets(0, 0, 30, 0);
            gbc.gridy = 9;
            centerPanel.add(musicSlider, gbc);
            
            gbc.insets = new Insets(0, 0, 0, 0);
            gbc.gridy = 10;
            centerPanel.add(sfxLabel, gbc);
             
            gbc.gridy = 11;
            centerPanel.add(sfxSlider, gbc);
            
        drawPane.add(centerPanel);
        contentPane.add(drawPane);
        validate();
    }
}