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
public class Parenthetical extends Line 
{
    public Character speaker;
    
    protected Parenthetical(Screenplay script, int offset, Element e, lineType type) throws BadLocationException, LineException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        setParenDisplayValues();
    }
    
    protected Parenthetical(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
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
    // the line should never be cracked. But if the line isn't the first parenthetical
    // in the div, the div should be cracked. Otherwise, the page break goes before the div.
    // Return the starting offset of the next element in the script.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, LineException
    {
        // Is this the first paren?
        if(input.isFirstTypeOfLine(input.lines[targetIndex]))
        {
            // No cracking needed. Page break before the div.
            page.pageCount++;
            page.resetLinesLeft();
            return script.insertPageBreakBefore(input, page.pageCount);
        }
        
        // Can't be easy; div needs cracking.
        // We must create the R div
        // Grab the character line from the L div, if there is one.
        
        // Create an array of Lines starting with char line, then everything to
        // the right of targetIndex in L div.
        
        // Create an empty div for R div
        
        // Update L div with truncated list
        
        // Insert page break, then R div
        
        
        
        
    }
}
