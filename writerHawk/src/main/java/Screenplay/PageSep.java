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
public class PageSep extends Line 
{
    protected PageSep(Screenplay script, int offset, Element e, lineType type) throws BadLocationException
    {
        super(script, offset, e, type);
        setPageSepDisplayValues();
    }
    
    protected PageSep(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
        setPageSepDisplayValues();
    }
    
    private void setPageSepDisplayValues()
    {
        this.setDisplayValues(
                0,  // Width
                0,  // Margin
                0,  // CharLength
                0); // Padding
    }
    
    // I'm still not convinced this line will ever be generated, but just in case.
    // Method is almost certainly wrong. But it will be obviously wrong, so picking it up
    // as a bug will be easy.
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, LineException, Div.DivException
    {
        page.pageCount++;
        page.resetLinesLeft();
        return script.insertPageBreakBefore(input, page.pageCount);
    }
}
