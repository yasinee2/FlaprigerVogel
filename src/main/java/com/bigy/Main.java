package com.bigy;

import java.util.Random;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.channels.Pipe;

import javax.imageio.ImageIO;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.Point;

import com.bigy.BirdPipe;

public class Main extends JPanel {


    private final int PipeAnzahl = 4;
    private int PipeSpeed = 2;
    private int PipeHeightDifference = 20000; //ka warum die Zahl so groß ist tbh

    private final int JumpForce = -30;
    private Graphics graphics;

    private int birdPos = 0;
    private int birdStartX = 20;
    private float birdSpeed = 1;
    private double GravForce = 0.5;
    private boolean pressingSpace = false;
    int SpaceTime = 0;
    int MaxSpaceTime = 300;

    private Boolean dead = false;
    private int DeathHeight;

    BirdPipe pipe = new BirdPipe();

    private int PipeWidth = 190;
    private Point[] PipesPos;
    private BirdPipe[] PipeBuffer = new BirdPipe[PipeAnzahl];

    private Point ScreenSize;

    private BufferedImage bird;
    private BufferedImage DeathScreen;
    private Point restardBtnPos;


    private boolean start = false;

    public Main() {
        try {
            bird = ImageIO.read(Main.class.getResource("/Unbenannt.png"));
            DeathScreen = ImageIO.read(Main.class.getResource("/gg.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        GenFrames();
        initListeners();
        setFocusable(true);


    }

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setSize(java.awt.Toolkit.getDefaultToolkit().getScreenSize());
        frame.add(new Main());
        frame.setTitle("Flappriger VogelGHG");
        frame.setVisible(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        this.graphics = graphics;
        super.paintComponent(graphics);
        ScreenSize = new Point(getWidth(),getHeight());


        graphics.setColor(Color.GRAY);
        graphics.fillRect(0, 0, getWidth(), getHeight());

        graphics.setColor(Color.WHITE);
        graphics.drawImage(bird, birdStartX ,birdPos, this);

        restardBtnPos =  new Point((getWidth()/2)-DeathScreen.getHeight(), (getHeight()/2)-DeathScreen.getHeight());
        if (dead){graphics.drawImage(DeathScreen, (getWidth()/2)-DeathScreen.getHeight(), (getHeight()/2)-DeathScreen.getHeight(), this);}



        if (!start){
            for (int i=0; i != PipeAnzahl; i++){
                PipeBuffer[i] = new BirdPipe();
                PipeBuffer[i].PosX += ScreenSize.x/2 + (PipeWidth*2) * i + 1;
            }
            start = true;
        };
        GenPipes();
    }

    private void GenFrames() {
        DeathHeight = 756; //ScreenSize.y - bird.getHeight()

        //Jump physics

        Timer timer = new Timer(10, e -> {
            dead = (birdPos > DeathHeight || birdPos < 0);



            if (pressingSpace && SpaceTime < MaxSpaceTime){
                if (SpaceTime > -10){
                    SpaceTime--;
                }
                birdSpeed = SpaceTime;
                System.out.println(SpaceTime);
            }
            if (!pressingSpace){SpaceTime = 0;}

            try {
                for (BirdPipe pipe : PipeBuffer){
                    if (pipe.PosX - PipeWidth / 2 < birdStartX){
                        if (birdPos < pipe.PosY - bird.getHeight()*2 || birdPos > pipe.PosY + bird.getHeight()*2){
                        dead = true;
                        }
                    }
                }
            } catch (Exception err) {System.out.println(err);}

            birdSpeed += GravForce;

            if (!dead){
                birdPos += birdSpeed;
            }
            repaint();
        });
        timer.start();
    }

    private void initListeners() {
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    pressingSpace = true;
                }
            }
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    pressingSpace = false;
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    if (e.getX() > restardBtnPos.x && e.getX() < restardBtnPos.x + DeathScreen.getWidth()){}else{return;} // between right x pos'
                    if (e.getY() > restardBtnPos.y && e.getY() < restardBtnPos.y + DeathScreen.getHeight()){}else{return;}// between right y pos'
                    if (!dead){return;}
                    restard();
                }
            }
        });
    }

    private void restard(){
        start = false;
        GenPipes();
        birdPos = 20;
        birdSpeed = 1;
        dead = false;
    }

    int x = 0;

    private void GenPipes(){
        if (dead){
            return;
        }
        //moves pipes
        for (BirdPipe pos : PipeBuffer) {
            checkHeightDiff();
            DrawPipe(pos.PosY,pos.PosX);
            pos.PosX -= PipeSpeed;

            if (pos.PosX < 0 - PipeWidth){
                pos.PosX = ScreenSize.x + PipeWidth;
                pos.newYPos();
            }
        }
    }


    private void DrawPipe(int middle, int x){
        final int outlineWidth = 5;
        int PipeSpace = bird.getHeight()*3;

        //Lower pipe
        Point[] PipeUPos = {
        new Point(20 + x, middle + PipeSpace),
        new Point(200 + x, 80 + middle + PipeSpace),
        new Point(30 + x, 80 + middle + PipeSpace),
        new Point(190 + x, ScreenSize.y),
        };
        DrawPipeGeometry(PipeUPos, outlineWidth);

        //Upper pipe
        Point[] PipeLPos = {
        new Point(20 + x, middle - PipeSpace),
        new Point(200 + x, 80 + middle - PipeSpace),
        new Point(30 + x, 0),
        new Point(190 + x, 80 + middle - PipeSpace)
        };
        DrawPipeGeometry(PipeLPos, outlineWidth);
    }

    /**
    * Geometry must be:<br>
    * top left pos of the tip <br>
    * bottom right pos of the tip<br>
    *<br>
    * top left pos of main body<br>
    * bottom right pos of main body<br>
    * @param Geometry
 */
    private void DrawPipeGeometry(Point[] Geometry, int outlineWidth){
        graphics.setColor(Color.BLACK);
        graphics.fillRect(Geometry[2].x - outlineWidth, Geometry[2].y - outlineWidth, Math.abs(Geometry[2].x - Geometry[3].x) + outlineWidth*2, Math.abs(Geometry[2].y - Geometry[3].y ) + outlineWidth*2); //MAIN OUTLINE
        graphics.setColor(Color.GREEN);
        graphics.fillRect(Geometry[2].x,Geometry[2].y,Math.abs(Geometry[2].x-Geometry[3].x),Math.abs(Geometry[2].y-Geometry[3].y)); //MAIN
        graphics.setColor(Color.BLACK);
        graphics.fillRect(Geometry[0].x - outlineWidth,Geometry[0].y  - outlineWidth,Math.abs(Geometry[0].x - Geometry[1].x) + outlineWidth*2, Math.abs(Geometry[0].y - Geometry[1].y ) + outlineWidth*2); //TIP OUTLINE
        graphics.setColor(Color.GREEN);
        graphics.fillRect(Geometry[0].x,Geometry[0].y,Math.abs(Geometry[0].x-Geometry[1].x),Math.abs(Geometry[0].y-Geometry[1].y)); //TIP

        PipeWidth = Math.abs(Geometry[0].x - Geometry[1].x) + outlineWidth*2;
    }

    private int randomi(int min, int max){
        int number = new Random().nextInt(Math.abs(max - min + 1)) + min;
        return Math.abs(number);
    }


    private void checkHeightDiff(){
        for (int i = 0; i < PipeBuffer.length -1; i++){
            if (Math.abs(PipeBuffer[i].PosY - PipeBuffer[i+1].PosY) > PipeHeightDifference){
                PipeBuffer[i].newYPos();
                System.out.println("new Pos");
            }

        }

    }
}
