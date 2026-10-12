/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import java.util.ArrayList;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
public class Character extends Line 
{
    protected Character(Screenplay script, int offset, Element e, lineType type) throws BadLocationException, CharacterException, LineException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        this.setDisplayValues(35, 12, 35, 0);
    }
    
    
    
    
    
    
    public static class CharacterException extends LineException
    {
        public CharacterException(String m)
        {
            super(m);
        }
    }
}

