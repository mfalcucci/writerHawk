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
public class Div extends ScreenplayElement
{
    // List of all the Line objects contained in the Div.
    public Line[] lines;
    
    private int padding;
    
    public Div(Screenplay script, Element e) throws BadLocationException, ScreenplayElementException
    {
        // Check that the given element is actually a div.
        if(!e.getName().equals("div"))
        {
            if(e.getParentElement().getName().equals("div"))
                e = e.getParentElement();
            else
                throw new DivException("Input child is not a div!");
        }
        
//        this.script = script;
//        this.e = e;
//        this.cracked = script.isCracked(e);
        super(script, e);
        
        // Get all the lines in the div.
        this.lines = new Line[e.getElementCount()];
        for(int i = 0; i < e.getElementCount(); i++)
        {
            lines[i] = Line.getLine(script, e.getElement(i));
        }
        
        if(this.lines[lines.length - 1].type == lineType.ACTION || this.lines[lines.length - 1].type == lineType.SCENE)
        {
            padding = 0;
        }
        else
        {
            padding = 1;
        }
    }
    
    public Div(Screenplay script, int offset) throws BadLocationException, ScreenplayElementException
    {
        Element e = script.document.getParagraphElement(offset);
        this(script, e);
    }
    
    // Seperating this constructor from the public one so it isn't accidentally called.
    // Creates an empty Div without a literal element object inside it.
    private Div(Screenplay script, Line[] lines, boolean cracked)
    {
        super(script, cracked);
        this.lines = lines;
    }
    
    // Creates an empty Div object with no element links to the script.
    public static Div createEmptyDiv(Screenplay script, Line[] lines, boolean cracked)
    {
        return new Div(script, lines, cracked);
    }
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  METHODS  //////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Crack the div into two parts.
    // If the target index is a dialogue or parenthetical, import the
    // character line from the original div.
    // If the duplicate flag is true, then the target line must appear in both
    // halves of the div. Otherwise, the div well seperate before the targetIndex.
    // Note: this method does not adjust the content of the input div. That must be done at a later step.
    // Return the second half of the div.
    public Div crackDiv(int targetIndex, boolean duplicate) throws BadLocationException, ScreenplayElementException
    {
        Line[] newList;
        int i;
        boolean isTargetDiagOrParen = lines[targetIndex].type == lineType.PAREN || lines[targetIndex].type == lineType.DIALOGUE;
        
        // Get the caret offset to the target index, for caret position tracking.
        int offsetToTargetIndex = 0;
        for(int j = 0; j <= targetIndex; j++)
        {
            offsetToTargetIndex += lines[targetIndex].content.length() + 1;
        }
        
        // If the targetIndex is a character or paren line, we need to import the
        // div's character line, if one exists. Otherwise, we can skip it.
        if(isTargetDiagOrParen && lines[0].type == lineType.CHAR)
        {
            newList = new Line[1 + lines.length - targetIndex];
            newList[0] = Line.createEmptyLine(script, lines[0].type, lines[0].content, false);
            script.pager.currPosAdd(lines[0].content.length() + 1, this.e, offsetToTargetIndex); // Add plus 1 to the offset to account for the newline character.
            i = 1;
        }
        else if(isTargetDiagOrParen && lines[1].type == lineType.CHAR)
        {
            newList = new Line[1 + lines.length - targetIndex];
            newList[0] = Line.createEmptyLine(script, lines[1].type, lines[1].content, false);
            script.pager.currPosAdd(lines[1].content.length() + 1, this.e, offsetToTargetIndex); // Add plus 1 to the offset to account for the newline character.
            i = 1;
        }
        else
        {
            newList = new Line[lines.length - targetIndex];
            i = 0;
        }
        
        // Copy all lines after the targetIndex (inclusive) to newList.
        System.arraycopy(lines, targetIndex, newList, i, lines.length - targetIndex);
        
        // Do we need to create a duplicate of the target line in the original div?
        if(duplicate)
        {
            // Truncate the original array down to size, including targetIndex.
            // Then, replace the target with a duplicate.
            lines = copyOf(lines, targetIndex + 1);
            lines[targetIndex] = Line.createEmptyLine(script, lines[targetIndex].type, lines[targetIndex].content, lines[targetIndex].cracked);
        }
        else
        {
            // Truncate the original array down to size, excluding targetIndex.
            lines = copyOf(lines, targetIndex);
        }
        
        return createEmptyDiv(script, newList, true);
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
    
    // Reconstructs the div based on its element object.
    // Used when the internals of a div have changed, but not the element itself.
    public void refreshDiv() throws BadLocationException, ScreenplayElementException
    {
        this.lines = new Line[e.getElementCount()];
        for(int i = 0; i < e.getElementCount(); i++)
        {
            lines[i] = Line.getLine(script, e.getElement(i));
        }
        
        this.cracked = super.isCracked();
    }
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  GETTERS & SETTERS  //////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    @Override
    public String getHTML()
    {
        return "<div data-cracked=\"" + cracked + "\">" + Line.createHTML(lines) + "</div>";
    }
    
    public int getCrackedLineIndex()
    {
        for(int i = 0; i < lines.length; i++)
        {
            if(lines[i].cracked)
                return i;
        }
        return -1;
    }
    
    
    
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public static class DivException extends ScreenplayElementException
    {
        public DivException(String m) 
        {
            super(m);
        }
    }
}
