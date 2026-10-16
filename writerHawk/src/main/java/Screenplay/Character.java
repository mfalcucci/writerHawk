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
        setCharacterDisplayValues();
    }
    
    protected Character(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
        setCharacterDisplayValues();
    }
    
    private void setCharacterDisplayValues()
    {
        this.setDisplayValues(
                35, // Width
                12, // Margin
                35, // CharLength
                0); // Padding
    }
    
    
    
    
    public static class CharacterException extends LineException
    {
        public CharacterException(String m)
        {
            super(m);
        }
    }
}

