/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import java.io.IOException;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import mfal.writerhawk.text2Html;

/**
 *
 * @author thesu
 */
public abstract class ScreenplayElement 
{
    // Parent screenplay and literal element object.
    protected Screenplay script;
    protected Element e;
    public boolean cracked;
    int padding;
    
    // Creates a ScreenplayElement object.
    protected ScreenplayElement(Screenplay script, Element e)
    {
        this.script = script;
        this.e = e;
        this.cracked = isCracked();
    }

    // Creates an empty ScreenplayElement object with no actual element inside it.
    protected ScreenplayElement(Screenplay script, boolean cracked)
    {
        this.script = script;
        this.e = null;
        this.cracked = cracked;
    }
    
    // Used to create ScreenplayElements based on what kind of element the input e is.
    public static ScreenplayElement getScreenplayElement(Screenplay script, Element e) throws BadLocationException, Line.LineException, Div.DivException, ScreenplayElementException
    {
        String parent = e.getParentElement().getName();
        String child = e.getName();
        
        // Dumb nested switch, but it'll have to do.
        switch (parent)
        {
            case "body":
            {
                switch (child)
                {
                    case "p":
                    {
                        return Line.getLine(script, e);
                    }
                    case "div":
                    {
                        return new Div(script, e);
                    }
                    case "p-implied":
                    {
                        return new PageSep(script, e);
                    }
                    default:
                    {
                        throw new ScreenplayElementException("Parent " + parent + " and Child " + child + " are an unknown element type!");
                    }
                }
            }
            case "div":
            {
                return new Div(script, e);
            }
            case "p-implied":
            {
                return new PageSep(script, e);
            }
            default:
            {
                throw new ScreenplayElementException("Parent " + parent + " and Child " + child + " are an unknown element type!");
            }
        }
    }
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    
//    private static ScreenplayElementType getElementType(Element e)
//    {
//        return switch (e.getParentElement().getName()) 
//        {
//            case "div" -> ScreenplayElementType.DIV;
//            case "p" -> ScreenplayElementType.LINE;
//            default -> ScreenplayElementType.ERROR;
//        };
//    }
    
    // Returns true if the element is cracked. False otherwise.
    boolean isCracked()
    {
        boolean output;
        try
        {
            output = Boolean.parseBoolean(e.getAttributes().getAttribute("data-cracked").toString());
        }
        catch(NullPointerException ex)
        {
            output = false;
        }
        
        return output;
    }
    
    protected static boolean isPageBreak(Element e)
    {
        return e.getName().equals("p-implied") || e.getParentElement().getName().equals("p-implied");
    }
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  GETTERS & SETTERS  //////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    public abstract String getHTML();
    
    public final int getStart()
    {
        return this.e.getStartOffset();
    }
    
    public final int getEnd()
    {
        return this.e.getEndOffset();
    }
    
    public final int getPadding()
    {
        return this.padding;
    }
    
    
    
    public enum ScreenplayElementType
    {
        LINE,
        DIV,
        ERROR;
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public static class ScreenplayElementException extends Exception
    {
        public ScreenplayElementException(String m)
        {
            super(m);
        }
    }
}
