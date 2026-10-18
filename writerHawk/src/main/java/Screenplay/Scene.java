/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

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
    
    protected Scene(Screenplay script, int offset, Element e, lineType type) throws BadLocationException, LineException, SceneException
    {
        super(script, offset, e, type);
        // Set the width, margin, charLength, and padding values.
        setSceneDisplayValues();
    }
    
    protected Scene(Screenplay script, lineType type, String content) throws BadLocationException
    {
        super(script, type, content);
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
    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, LineException
    {
        page.pageCount++;
        page.resetLinesLeft();
        return script.insertPageBreakBefore(input, page.pageCount);
    }
    
    
    
    
    
    
    
    public static class SceneException extends LineException
    {
        public SceneException(String m)
        {
            super(m);
        }
    }
}
