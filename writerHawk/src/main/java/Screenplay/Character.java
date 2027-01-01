/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Div.DivException;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
public class Character extends Line 
{
    protected Character(Screenplay script, Element e, lineType type) throws BadLocationException, CharacterException, LineException
    {
        super(script, e, type);
        // Set the width, margin, charLength, and padding values.
        setCharacterDisplayValues();
    }
    
    protected Character(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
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
    
    
    // Paginate the line, specifically for CHARACTER lines.
    // This is called when the character line is inside a div. In this case,
    // the line should never be cracked. The page break always goes before the div.
    // Return the starting offset of the next element in the script.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, ScreenplayElementException
    {
        script.pager.currPosAdd(script.pager.pageBreakLength, input.e);
        page.pageCount++;
        page.resetLinesLeft();
        script.insertPageBreakBefore(input, page.pageCount);
        input.refreshDiv();
        
        // Edge case: what if the entire input is too big to fit in a single page?
        // We know that the target index will either be the first or second line.
        int totalLines;
        if(input.lines[0].type == lineType.SCENE)
        {
            totalLines = inputLineLengths[0].length + inputLineLengths[1].length;
        }
        else
        {
            totalLines = inputLineLengths[0].length;
        }
        
        // TODO: come up with a better solution than this. For example, possibly force a crack.
        if(totalLines > page.linesLeft)
        {
            throw new LineException("This line cannot fit on this page, and cannot be cracked!");
        }
        
        // We need to paginate this div again, to get an accurate line count.
        // This time, force a crack if needed.
        return page.paginateElement(input, true);
    }
    
    
    
    
    public static class CharacterException extends LineException
    {
        public CharacterException(String m)
        {
            super(m);
        }
    }
}

