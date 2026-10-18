/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Line.LineException;
import java.util.ArrayList;
import static java.util.Arrays.copyOf;
import static java.util.Arrays.copyOfRange;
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
    
    public static final int padding = 1;
    
    public Div(Screenplay script, Element e) throws BadLocationException, LineException, DivException
    {
        if(!e.getName().equals("div"))
        {
            if(e.getParentElement().getName().equals("div"))
                e = e.getParentElement();
            else
                throw new DivException("Input child is not a div!");
        }
        
        this.script = script;
        this.e = e;
        this.start = e.getStartOffset();
        this.end = e.getEndOffset();
        
        this.lines = new Line[e.getElementCount()];
        for(int i = 0; i < e.getElementCount(); i++)
        {
            lines[i] = Line.getLine(script, e.getElement(i));
        }
    }
    
    public Div(Screenplay script, int offset) throws BadLocationException, LineException, DivException
    {
        Element e = script.document.getParagraphElement(offset);
        this(script, e);
    }
    
    // Seperating this constructor from the public one so it isn't accidentally called.
    private Div(Screenplay script, Line[] lines)
    {
        this.script = script;
        this.e = null;
        this.lines = lines;
    }
    
    // Creates an empty Div object with no element links to the script.
    public static Div createEmptyDiv(Screenplay script, Line[] lines)
    {
        return new Div(script, lines);
    }
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  METHODS  //////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Split the div into two parts, seperating after the target index.
    // If the target index is a dialogue or parenthetical, import the
    // character line from the original div.
    // Return the second half of the div.
    public Div splitDiv(int targetIndex)
    {
        Line [] newList = copyOfRange(lines, targetIndex + 1, lines.length);
        lines = copyOf(lines, targetIndex + 1);
        return createEmptyDiv(script, newList);
    }
    
    // Determines if the inputted Line object is the first of its kind in the div.
    // Returns true is it is, false otherwise.
    // If the input line is not in the div at all, returns false.
    public boolean isFirstTypeOfLine(Line target)
    {
        for(int i = 0; i < lines.length; i++)
        {
            if(target.type == lines[i].type)
            {
                if(target == lines[i])
                    return true;
                else
                    return false;
            }
        }
        
        return false;
    }
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  GETTERS & SETTERS  //////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    public String getHTML()
    {
        return "<div>" + Line.createHTML(lines) + "</div>";
    }
    
    
    
    
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public static class DivException extends Exception
    {
        public DivException(String m) 
        {
            super(m);
        }
    }
}
