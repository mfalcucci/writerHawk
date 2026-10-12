/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Line.LineException;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
// A collection of line objects that tend to go together.
public class Div 
{
    // Parent screenplay and literal element object.
    public Screenplay script;
    public Element e;
    
    // Starting and ending offsets of div.
    public int start;
    public int end;
    
    // List of all the Line objects contained in the Div.
    public Line[] lines;
    
    public Div(Screenplay script, Element e) throws BadLocationException, LineException, DivException
    {
        if(!e.getName().equals("div"))
            throw new DivException("Input child is not a div!");

        this.script = script;
        this.e = e;
        this.start = e.getStartOffset();
        this.end = e.getEndOffset();
        
        lines = new Line[e.getElementCount()];
        for(int i = 0; i < e.getElementCount(); i++)
        {
            lines[i] = Line.getLine(script, e.getElement(i));
        }
    }
    
    
    
    
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    private static class DivException extends Exception
    {
        public DivException(String m) 
        {
            super(m);
        }
    }
}
