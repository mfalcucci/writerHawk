/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Div.DivException;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 *
 * @author falcu
 */
public class Scene extends Line 
{
    public Line sceneStart;
    
    // Creates a "full" Scene object, with an element attached.
    protected Scene(Screenplay script, Element e, lineType type) throws BadLocationException, LineException, SceneException
    {
        super(script, e, type);
        // Set the width, margin, charLength, and padding values.
        setSceneDisplayValues();
    }
    
    // Creates an "empty" Scene object, with no elements attached.
    protected Scene(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        super(script, type, content, cracked);
        setSceneDisplayValues();
    }
    
    private void setSceneDisplayValues()
    {
        this.setDisplayValues(
                60, // Width
                0,  // Margin
                60, // CharLength
                1); // Padding
    }
    
    @Override
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, ScreenplayElementException
    {
        script.pager.currPosAdd(script.pager.pageBreakLength, input.e);
        page.pageCount++;
        page.resetLinesLeft();
        script.insertPageBreakBefore(input, page.pageCount);
        input.refreshDiv();
        
        // Edge case: what if the target line is too big to fit in a single page?
        if(inputLineLengths[targetIndex].length > page.linesLeft)
        {
            throw new LineException("This line cannot fit on this page, and cannot be cracked!");
        }
        
        // We need to paginate this div again, to get an accurate line count.
        // This time, force crack if needed.
        return page.paginateElement(input, true);
    }
    
    
    
    
    
    
    
    public static class SceneException extends ScreenplayElementException
    {
        public SceneException(String m)
        {
            super(m);
        }
    }
}
