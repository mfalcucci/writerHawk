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
public class PageSep extends Line 
{
    protected PageSep(Screenplay script, int offset, Element e, lineType type) throws BadLocationException
    {
        super(script, offset, e, type);
        setPageSepDisplayValues();
    }
    
    protected PageSep(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
        setPageSepDisplayValues();
    }
    
    private void setPageSepDisplayValues()
    {
        this.setDisplayValues(
                0,  // Width
                0,  // Margin
                0,  // CharLength
                0); // Padding
    }
}
