package Project3_Jaruard;
    
    import java.awt.Image;
    import javax.swing.ImageIcon;
    import javax.sound.sampled.*;

interface MyConstants{
    static final String PATH             = "src/main/java/Project3_Jaruard/resources/";
    static final String FILE_BG          = PATH + "spacebackground.jpg";
    static final String FILE_SPACESHIP   = PATH + "spaceship.png";
    static final String FILE_ALIEN       = PATH + "alien.png";
    static final String FILE_EXPLODE     = PATH + "explode.gif";
    static final String FILE_BLUE_BULLET = PATH + "blue_bullet.png";
    static final String FILE_THEME       = PATH + "Theme.wav";
    static final String FILE_GAMEOVER    = PATH + "gameover.wav";
    static final String FILE_LASER       = PATH + "laser-fx.wav";
    static final String FILE_HIT         = PATH + "hit-fx.wav";
    static final String FILE_THEME2      = PATH + "Relic.wav";


            
    static final int FRAMEWIDTH  = 1366;
    static final int FRAMEHEIGHT = 768;
    
    //settings
    static final int ALIENSPEED_SUPERSLOW = 50;     static final int ALIENTSPEED_SUPERSLOW_AMOUNTMAX = 30; //THE AMOUNT OF MAX ALIEN ACCORDING TO SPEED
    static final int ALIENSPEED_SLOW = 30;          static final int ALIENTSPEED_SLOW_AMOUNTMAX = 25;
    static final int ALIENSPEED_NORMAL = 10;        static final int ALIENTSPEED_NORMAL_AMOUNTMAX = 20;
    static final int ALIENSPEED_FAST = 5;           static final int ALIENTSPEED_FAST_AMOUNTMAX = 15;
    static final int ALIENSPEED_SUPERFAST = 2;      static final int ALIENTSPEED_SUPERFAST_AMOUNTMAX = 10;
    
    static final int ALIENSPAWNDURATION=5000; //1000 = 1 sec
    
    //ingame
    static final int SPACESHIPWIDTH  = 150;
    static final int SPACESHIPHEIGHT = 56;
    
    static final int ALIENWIDTH  = 100;
    static final int ALIENHEIGHT = 100;
    
    static final int BLUEBULLETWIDTH     = 30;
    static final int BLUEBULLETHEIGHT    = 60;
    static final int BLUEBULLETSPEED     = 10; //the lower, the faster
    static final int BLUEBULLETDURATION  = 1000; //the lower, the more frequency of shot
}

class MyImageIcon extends ImageIcon{
    public MyImageIcon(String fname)    {super(fname);};
    public MyImageIcon(Image image)     {super(image);};
    
    public MyImageIcon resize(int width, int height)
    {
	Image oldimg = this.getImage();
	Image newimg = oldimg.getScaledInstance(width, height, java.awt.Image.SCALE_DEFAULT);
        return new MyImageIcon(newimg);
    }
}

class MySoundEffect
{
    private Clip         clip;
    private FloatControl gainControl;      
    private float previousVolume = 0 ;
    private float currentVolume = 0;
    boolean mute = false;

    public MySoundEffect(String filename)
    {
	try
	{
            java.io.File file = new java.io.File(filename);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
            clip = AudioSystem.getClip();
            clip.open(audioStream);            
            gainControl = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
	}
	catch (Exception e) { e.printStackTrace(); }
    }
    public void playOnce()             { clip.setMicrosecondPosition(0); clip.start(); }
    public void playLoop()             { clip.loop(Clip.LOOP_CONTINUOUSLY); }
    public void stop()                 { clip.stop(); }
    public void volumeUp()
    {
        currentVolume += 1.0f;
        if(currentVolume > 6.0f) {currentVolume=6.0f;}
        gainControl.setValue(currentVolume);
    }
    public void volumeDown()
    {
        currentVolume -= 1.0f;
        if(currentVolume < -80f) {currentVolume=-80.0f;}
        gainControl.setValue(currentVolume);
    }
public void setVolume(float volume) {
    if (gainControl != null) {
         //Ensure volume is within the valid range [0.0, 1.0]
        if (volume < 0.0f) {
            volume = 0.0f;  // Volume cannot be negative
        } else if (volume > 1.0f) {
            volume = 1.0f;  // Volume cannot exceed 1.0
        }
        
        // Calculate the logarithmic volume
        float newVolume = (float) (Math.log10(volume) * 20);

        // Ensure newVolume is within the gainControl's valid range
        //newVolume = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), newVolume));

        System.out.println("Adjusted volume: " + newVolume);
        
        // Set the volume level
        gainControl.setValue(newVolume);
    }
}

    public void volumeMute(){
        if(mute ==false){
        previousVolume = currentVolume;
        currentVolume = -80.0f;
        gainControl.setValue(currentVolume);
        mute = true;
        }
        else if(mute==true){
        currentVolume = previousVolume;
        gainControl.setValue(currentVolume);
        mute = false;
        
        }
    
    }
}