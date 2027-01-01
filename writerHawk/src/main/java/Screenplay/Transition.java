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
public class Transition extends Line
{
    protected Transition(Screenplay script, Element e, lineType type) throws BadLocationException
    {
        super(script, e, type);
        // Set the width, margin, charLength, and padding values.
        setTransDisplayValues();
    }
    
    protected Transition(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
        setTransDisplayValues();
    }
    
    private void setTransDisplayValues()
    {
        this.setDisplayValues(
                60, // Width
                45,  // Margin
                15, // CharLength
                1); // Padding
    }
    
    // I don't know if this method is actually right.
    // Transitions can't be in a div, but one was, do we really want to PB the whole div?
    // Who's the say. I'll fix this later.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, ScreenplayElementException
    {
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
