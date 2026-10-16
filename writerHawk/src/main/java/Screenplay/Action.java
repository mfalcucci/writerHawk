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
public class Action extends Line 
{
    protected Action(Screenplay script, int offset, Element e, lineType type) throws BadLocationException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        setActionDisplayValues();
    }
    
    protected Action(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
        setActionDisplayValues();
    }
    
    private void setActionDisplayValues()
    {
        this.setDisplayValues(
                60, // Width
                0,  // Margin
                60, // CharLength
                1); // Padding
    }
    
}
