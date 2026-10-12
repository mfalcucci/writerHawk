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
public class Transition extends Line
{
    protected Transition(Screenplay script, int offset, Element e, lineType type) throws BadLocationException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        this.setDisplayValues(60, 45, 15, 1);
    }
}
