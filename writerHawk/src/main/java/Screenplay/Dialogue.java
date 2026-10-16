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
public class Dialogue extends Line 
{
    protected Dialogue(Screenplay script, int offset, Element e, lineType type) throws BadLocationException, LineException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        setDialogueDisplayValues();
    }
    
    protected Dialogue(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
        setDialogueDisplayValues();
    }
    
    private void setDialogueDisplayValues()
    {
        this.setDisplayValues(
                43, // Width
                6,  // Margin
                37, // CharLength
                0); // Padding
    }
    
}
