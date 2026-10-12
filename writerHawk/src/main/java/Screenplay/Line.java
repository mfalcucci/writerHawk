/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;

/**
 *
 * @author falcu
 */
// Line objects are the actual content of a screenplay. They describe the actual written lines.
public abstract class Line 
{
    public lineType type;
    public String content;
    
    // Parent screenplay and literal element object.
    public Screenplay script;
    public Element e;
    
    // Starting and ending offsets of element object.
    public int start;
    public int end;
    
    // Values of how to display the line.
    private int width;
    private int margin;
    private int charLength;
    private int padding;
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////  CONSTRUCTORS  ///////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    protected Line(Screenplay script, int offset, Element e, lineType type) throws BadLocationException
    {
        this.script = script;
        this.e = e;
        this.start = e.getStartOffset();
        this.end = e.getEndOffset() - 1;
        this.type = lineType.toType(e.getAttributes().getAttribute(HTML.Attribute.CLASS).toString());
        this.content = script.document.getText(start, end - start);
    }
    
    // The real constructors that will create the correct kind of line object.
    public static Line getLine(Screenplay script, int offset, Element e) throws BadLocationException, LineException, Character.CharacterException, NullPointerException
    {
        lineType type = lineType.toType(e.getAttributes().getAttribute(HTML.Attribute.CLASS).toString());
        
        return switch (type) 
        {
            case SCENE -> new Scene(script, offset, e, type);
            case ACTION -> new Action(script, offset, e, type);
            case CHAR -> new Character(script, offset, e, type);
            case PAREN -> new Parenthetical(script, offset, e, type);
            case DIALOGUE -> new Dialogue(script, offset, e, type);
            case TRANS -> new Transition(script, offset, e, type);
            case PAGESEP -> new PageSep(script, offset, e, type);
            case ERROR -> null;
        };
    }
    
    public static Line getLine(Screenplay script, Element e) throws BadLocationException, LineException
    {
        return getLine(script, e.getStartOffset(), e);
    }
    
    public static Line getLine(Screenplay script, int offset) throws BadLocationException, LineException
    {
        Element e = script.document.getParagraphElement(offset);
        return getLine(script, offset, e);
    }
    
    public static Line getLine(javax.swing.JTextPane textPane, int offset) throws BadLocationException, LineException
    {
        return getLine(new Screenplay(textPane), offset);
    }
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  METHODS  //////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    @Override
    public String toString()
    {
        return "Name: " + e.getName() + " " + this.start + ", " + this.end + 
                "\nType: " + this.type + 
                "\nContent: " + content;
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  STATIC METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    public static lineType getLineType(Screenplay script, int offset)
    {
        // Stupid code snippit translation:
        // In the script, in the document,
        //      get the element at the offset,
        //      get the element's attributes,
        //      get the class attribute,
        //      covert the attribute to a string,
        //      covert the string to a lineType.
        try
        {
            return lineType.toType(script.document.getParagraphElement(offset).getAttributes().getAttribute(HTML.Attribute.CLASS).toString());
        }
        catch (NullPointerException ex)
        {
            // This can sometimes occur if there's no paragraph elements in the body text.
            return lineType.ERROR;
        }
    }
    
    // Gets the leader line of a group of lines.
    protected static Line getLeader(Screenplay script, Element e) throws BadLocationException, LineException
    {
        Element div = e.getParentElement();
        
        if(!div.getName().equals("div"))
        {
            throw new LineException("Parent Element is not a div!");
        }
        
        return getLine(script, div.getElement(0).getStartOffset(), div.getElement(0));
    }

    // Returns the line after the target line.
    // Assumes line is up to date.
    public static Line getNextLine(Line target) throws BadLocationException, LineException, Character.CharacterException, NullPointerException
    {
        return getLine(target.script, target.end);
    }

    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  GETTERS & SETTERS  //////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public int getWidth() 
    {
        return width;
    }

    public int getMargin() 
    {
        return margin;
    }

    public int getCharLength() 
    {
        return charLength;
    }
    
    public int getPadding() 
    {
        return padding;
    }
    
    protected void setDisplayValues(int width, int margin, int charLength, int padding)
    {
        this.width = width;
        this.margin = margin;
        this.charLength = charLength;
        this.padding = padding;
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public static class LineException extends Exception
    {
        public LineException(String m)
        {
            super(m);
        }
    }
}