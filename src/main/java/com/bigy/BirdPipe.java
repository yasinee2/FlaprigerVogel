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
import javax.imageio.ImageIO;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.Point;


public class BirdPipe extends JPanel {
    private final int max = 500;
    private final int min = 218;

    public int PosX;
    public int PosY = Math.abs(new Random().nextInt(Math.abs(max - min + 1)) + min);

    public int newYPos(){
        PosY = Math.abs(new Random().nextInt(Math.abs(max - min + 1)) + min);
        return PosY;
    }
}
