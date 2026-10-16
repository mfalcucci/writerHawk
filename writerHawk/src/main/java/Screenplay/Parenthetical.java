/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
public class Parenthetical extends Line 
{
    public Character speaker;
    
    protected Parenthetical(Screenplay script, int offset, Element e, lineType type) throws BadLocationException, LineException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        setParenDisplayValues();
    }
    
    protected Parenthetical(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
        setParenDisplayValues();
    }
    
    private void setParenDisplayValues()
    {
        this.setDisplayValues(
                20, // Width
                0,  // Margin
                20, // CharLength
                0); // Padding
    }
}
