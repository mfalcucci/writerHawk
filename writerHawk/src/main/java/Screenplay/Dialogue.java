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
public class Dialogue extends Line 
{
    protected Dialogue(Screenplay script, Element e, lineType type) throws BadLocationException, ScreenplayElementException
    {
        super(script, e, type);
        // Set the width, margin, charLength, and padding values.
        setDialogueDisplayValues();
    }
    
    protected Dialogue(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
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
    
    
    // Paginate the line, specifically for DIALOGUE lines.
    // This is called when the dialogue line is inside a div. In this case,
    // the line should be cracked, which also means cracking the div. If there is
    // a character line in the div, that should be brought to the new div as well.
    // Return the starting offset of the next element in the script.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, ScreenplayElementException, CrackingException
    {
        // Edge cases: what if there's the perfect amount of space?
        if(page.linesLeft == 0)
        {
            if(!input.isFirstTypeOfLine(input.lines[targetIndex]))
            {
                // Target line is not the first dialogue in the div.
                // Don't crack line, but do crack the div.
                // Crack the div.
                Div Rdiv = input.crackDiv(targetIndex, false);

                // Update Ldiv with the new content.
                script.updateDiv(input, input.lines);

                // Insert page break and Rdiv.
                script.pager.currPosAdd(script.pager.pageBreakLength, input.lines[targetIndex].e);
                page.pageCount++;
                page.resetLinesLeft();
                return script.insertPageBreakAfter(input, Rdiv, page.pageCount);
            }
            else
            {
                // Target line is the first dialogue in the div, and we know it can't be the last line in the div either.
                // Otherwise it wouldn't have gotten this far.
                // Page break before the input div, no amount of cracking will make this fit.
                script.pager.currPosAdd(script.pager.pageBreakLength, input.e);
                page.pageCount++;
                page.resetLinesLeft();
                script.insertPageBreakBefore(input, page.pageCount);
                input.refreshDiv();

                // We need to paginate this div again, to get an accurate line count.
                // This time, force a page break if needed.
                return page.paginateElement(input, true);
            }
        }
        
        // Crack the dialogue line.
        String[] contents = page.crackLineContent(input.lines[targetIndex], inputLineLengths[targetIndex][page.linesLeft - 1]);
        
        // Crack the div.
        Div Rdiv = input.crackDiv(targetIndex, true);
        
        // Update Ldiv with the new content.
        input.lines[input.lines.length - 1].content = contents[0];
        script.pager.currPosAdd(script.pager.pageBreakLength, input.lines[targetIndex].e, contents[0].length() + 1);
        script.updateDiv(input, input.lines);
        
        // Update Rdiv with the new content.
        if(Rdiv.lines[0].type == lineType.CHAR)
        {
            Rdiv.lines[1].content = contents[1];
            Rdiv.lines[1].cracked = true;
        }
        else
        {
            Rdiv.lines[0].content = contents[1];
            Rdiv.lines[0].cracked = true;
        }
        
        // Insert page break and Rdiv.
        page.pageCount++;
        page.resetLinesLeft();
        return script.insertPageBreakAfter(input, Rdiv, page.pageCount);
    }
}
