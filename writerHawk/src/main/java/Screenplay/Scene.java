/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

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
    }
    
    
    
    
    
    
    public static class SceneException extends LineException
    {
        public SceneException(String m)
        {
            super(m);
        }
    }
}
