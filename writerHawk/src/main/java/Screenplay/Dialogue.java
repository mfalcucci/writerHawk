/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import java.io.IOException;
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
    
    
    // Paginate the line, specifically for DIALOGUE lines.
    // This is called when the dialogue line is inside a div. In this case,
    // the line should be cracked, which also means cracking the div. If there is
    // a character line in the div, that should be brought to the new div as well.
    // Return the starting offset of the next element in the script.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, LineException, Div.DivException
    {
        

        // Edge cases where target is first dialogue
        // *** linesLeft == 0 (no space at all)
        // *** *** PB before div, no cracking will fix this.
        // *** else
        // *** Crack dialogue, crack div, update Ldiv and insert Rdiv w/ PB
        
        // Edge cases where target is not first dialogue
        // *** linesLeft == 0 (no space at all)
        // *** *** Don't crack line, but do crack div, import character line and paren, if they exist
        // else
        // Crack dialogue, crack div, update Ldiv and insert Rdiv w/ PB
        
        
        
        if(page.linesLeft == 0)
        {
            if(!input.isFirstTypeOfLine(input.lines[targetIndex]))
            {
                // Target line is not the first dialogue in the div.
                // Don't crack line, but do crack the div.
            }
            else
            {
                // Target line is the first dialogue in the div.
                // Page break before the input div, no amount of cracking will make this fit.
                page.pageCount++;
                page.resetLinesLeft();
                return script.insertPageBreakBefore(input, page.pageCount);
            }
        }
        
        // Crack the dialogue line.
        
        // Crack the div.
        
        // Update Ldiv with the new content.
        
        // Insert page break and Rdiv.
        
        
        
        // Old code, puts PB before the div
        
    }
}
