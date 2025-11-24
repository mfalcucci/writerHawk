/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mywriter;

import javax.swing.text.Position;

/**
 *
 * @author mfalcucci
 */
public class Scene 
{
    private String slugLine;
    private int length; // Stored as lines, will be displayed in pages.
    private Position pos; // Bookmark of where in the script the scene is.
    
    public Scene(String slugline, int length, Position pos)
    {
        this.slugLine = slugline;
        this.length = length;
        this.pos = pos;
    }

    public String getSlugLine() 
    {
        return slugLine;
    }

    public int getLength() 
    {
        return length;
    }

    public Position getPos() 
    {
        return pos;
    }
    
    // Returns the page length of the scene in proper fraction form, rounded and displayed in 8ths.
    // i.e 12/8 becomes 1 4/8.
    public String printLength()
    {
        return null;
    }
    
    
}
