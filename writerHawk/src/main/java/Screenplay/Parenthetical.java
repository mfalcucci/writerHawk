/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Div.DivException;
import java.io.IOException;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
public class Parenthetical extends Line 
{
    public Character speaker;
    
    protected Parenthetical(Screenplay script, Element e, lineType type) throws BadLocationException, ScreenplayElementException
    {
        super(script, e, type);
        // Set the width, margin, charLength, and padding values.
        setParenDisplayValues();
    }
    
    protected Parenthetical(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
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
    
    
    
    // Paginate the line, specifically for PAREN lines.
    // This is called when the parenthetical line is inside a div. In this case,
    // the line should never be cracked. If the line isn't the first parenthetical
    // in the div, the div should be cracked. Otherwise, the page break goes before the div.
    // Return the starting offset of the next element in the script.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, ScreenplayElementException
    {
        // Is this the first paren?
        if(input.isFirstTypeOfLine(input.lines[targetIndex]))
        {
            // Do not crack div. Page break before.
            script.pager.currPosAdd(script.pager.pageBreakLength, input.e);
            page.pageCount++;
            page.resetLinesLeft();
            script.insertPageBreakBefore(input, page.pageCount);
            input.refreshDiv();

            // We need to paginate this div again, to get an accurate line count.
            // This time, force a page break if needed.
            return page.paginateElement(input, true);
        }
        
        Element targetElement = input.lines[targetIndex].e;
        
        // The div must be cracked. The content does not need adjusting, however.
        Div Rdiv = input.crackDiv(targetIndex, false);
        
        // Adjust currPos to account for the page break and new character line, if appropriate.
        if(Rdiv.lines[0].type == lineType.CHAR)
            script.pager.currPosAdd(script.pager.pageBreakLength + Rdiv.lines[0].content.length() + 1, targetElement);
        else
            script.pager.currPosAdd(script.pager.pageBreakLength, targetElement);                                                   
        
        // Update Ldiv.
        script.updateDiv(input, input.lines);
        
        // Insert page break and Rdiv.
        page.pageCount++;
        page.resetLinesLeft();
        return script.insertPageBreakAfter(input, Rdiv, page.pageCount);
    }
}
