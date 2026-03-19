
package Project3_Jaruard;
    
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
    
public class MainGame_GameOver extends JFrame{
    private MainGame_GameOver currentFrame;
            
    private JPanel          contentPane;
    private JLabel          drawPane;

    private JRadioButton    []Rb;
    private ButtonGroup       bgroup;
    private MyImageIcon     backgroundImg;    
    
    private int framewidth  = MyConstants.FRAMEWIDTH;
    private int frameheight = MyConstants.FRAMEHEIGHT;
    
    private int score;
    
    MainApplication nextFrame;
    MainGame previousFrame;
    
    public Dimension setbuttonSize(int x, int y)    {return new Dimension(x, y);}
    public Font setFont(int x)                      {return new Font("Arial", Font.PLAIN, x);}
    
    public MainGame_GameOver(){
        initialize();
    }
    
    
    public MainGame_GameOver(MainGame pf, int s){
        previousFrame = pf;
        score=s;
        initialize();
    }
    
    
    public void initialize(){
        setTitle("Game Over");
        setSize(framewidth/2,frameheight-30);
        setVisible(true);
        setResizable(false);
        setLocationRelativeTo(previousFrame);
        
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
    
    public void AddComponents() {
        //background
        backgroundImg = new MyImageIcon(MyConstants.FILE_BG).resize(framewidth, frameheight);
        drawPane = new JLabel();
        drawPane.setIcon(backgroundImg);
        drawPane.setLayout(new BorderLayout());
        
        JLabel scoreLabel = new JLabel("SCORE : "+score);
        scoreLabel.setFont(setFont(30));
        scoreLabel.setForeground(Color.GREEN);
        
        JButton Return = new JButton("RETURN TO MAIN MENU");
            Return.setPreferredSize(setbuttonSize(200,30));   
            Return.addActionListener(
                new ActionListener(){
                    @Override public void actionPerformed(ActionEvent e){
                        try {
                            nextFrame = new MainApplication();
                        } catch (FontFormatException ex) {
                            Logger.getLogger(MainGame_GameOver.class.getName()).log(Level.SEVERE, null, ex);
                        } catch (IOException ex) {
                            Logger.getLogger(MainGame_GameOver.class.getName()).log(Level.SEVERE, null, ex);
                        }
                        nextFrame.setLocationRelativeTo(currentFrame);
                        nextFrame.setVisible(true);
                        previousFrame.dispose();
                        //previousFrame.setVisible(false);
                        currentFrame.dispose();
                        //currentFrame.setVisible(false);
                    }
                }
            );
            
        JButton Exit   = new JButton("EXIT THE GAME");
            Exit.setPreferredSize(setbuttonSize(200,30));   
            Exit.addActionListener(
                new ActionListener(){
                    @Override public void actionPerformed(ActionEvent e){
                        System.exit(0);
                    }
                }
            );
            
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setOpaque(false);
        
            GridBagConstraints gbc = new GridBagConstraints(); 
            
            gbc.insets = new Insets(0, 0, 50, 0); // (top, left, bottom, right) space
            
            gbc.gridy = 0;
            centerPanel.add(scoreLabel, gbc);
            
            gbc.insets = new Insets(0, 0, 30, 0);
            gbc.gridy = 1;
            centerPanel.add(Return, gbc);
            
            gbc.gridy = 2;
            centerPanel.add(Exit, gbc);
            
        drawPane.add(centerPanel);
        contentPane.add(drawPane);
        validate();
    }
}