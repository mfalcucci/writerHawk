/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Pager.CrackingException;
import java.io.IOException;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
public class Action extends Line 
{
    protected Action(Screenplay script, Element e, lineType type) throws BadLocationException
    {
        super(script, e, type);
        // Set the width, margin, charLength, and padding values.
        setActionDisplayValues();
    }
    
    protected Action(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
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
    
    // Paginate the line, specifically for ACTION lines.
    // This is called when the action line is inside a div. In this case,
    // the line can be cracked.
    // Return the starting offset of the next element in the script.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, ScreenplayElementException, CrackingException
    {
        int lineCount = inputLineLengths[targetIndex].length + input.getPadding();
        if(page.linesLeft - lineCount == -1)
        {
            // The div will just barely fit, it's the padding that brings it over.
            // Let the next loop deal with putting a page break in.
            page.linesLeft = 0;
            return input.getEnd();
        }
        else if(page.linesLeft == 0)
        {
            // No amount of cracking will fix this.
            script.pager.currPosAdd(script.pager.pageBreakLength, input.e);
            page.pageCount++;
            page.resetLinesLeft();
            script.insertPageBreakBefore(input, page.pageCount);
            input.refreshDiv();
            
            // We need to paginate this div again, to get an accurate line count.
            // This time, force crack if needed.
            return page.paginateElement(input, true);
        }
        
        // Div will not fit. We need to crack the action line.
        String[] contents = page.crackLineContent(input.lines[targetIndex], inputLineLengths[targetIndex][page.linesLeft - 1]);
                    
        // Update the target line.
        script.updateLine(input.lines[targetIndex], contents[0], input.lines[targetIndex].cracked);

        // Add a page break and new line after the input div.
        Line newLine = Line.createEmptyLine(script, input.lines[targetIndex].type, contents[1], true);
        script.pager.currPosAdd(script.pager.pageBreakLength, input.lines[targetIndex].e, contents[0].length() + 1); // Add plus 1 to the offset to account for the newline character.
        page.pageCount++;
        page.resetLinesLeft();
        return script.insertPageBreakAfter(input, newLine, page.pageCount);

    }
    
}
