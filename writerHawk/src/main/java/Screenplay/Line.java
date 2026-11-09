/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import Screenplay.Div.DivException;
import Screenplay.Pager.CrackingException;
import java.io.IOException;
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
    public boolean cracked;
    
    // Parent screenplay and literal element object.
    protected Screenplay script;
    protected Element e;
    
    // Values of how to display the line.
    private int width;
    private int margin;
    private int charLength;
    private int padding;
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////  CONSTRUCTORS  ///////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Builds a "full" line object with an element attached.
    protected Line(Screenplay script, int offset, Element e, lineType type) throws BadLocationException
    {
        this.script = script;
        this.e = e;
        this.type = lineType.toType(e.getAttributes().getAttribute(HTML.Attribute.CLASS).toString());
        this.content = script.document.getText(this.getStart(), this.getEnd() - this.getStart()).replace("\n", "");
        this.cracked = script.isCracked(e);
    }
    
    // Builds an "empty" line object with no element attached.
    protected Line(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        this.script = script;
        this.e = null;
        this.type = type;
        this.content = content;
        this.cracked = cracked;
    }
    
    // The real constructors that will create the correct kind of line object.
    public static Line getLine(Screenplay script, int offset, Element e) throws BadLocationException, LineException, Character.CharacterException, NullPointerException
    {
        lineType type= lineType.toType(e.getAttributes().getAttribute(HTML.Attribute.CLASS).toString());
        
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
    
    // Creates an "empty" line object with no element object. Used for inserting lines into the script.
    public static Line createEmptyLine(Screenplay script, lineType type, String content, boolean cracked) throws BadLocationException
    {
        return switch (type) 
        {
            case SCENE -> new Scene(script, type, content, cracked);
            case ACTION -> new Action(script, type, content, cracked);
            case CHAR -> new Character(script, type, content, cracked);
            case PAREN -> new Parenthetical(script, type, content, cracked);
            case DIALOGUE -> new Dialogue(script, type, content, cracked);
            case TRANS -> new Transition(script, type, content, cracked);
            case PAGESEP -> new PageSep(script, type, content, cracked);
            case ERROR -> null;
        };
    }
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  METHODS  //////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    @Override
    public String toString()
    {
        return "Name: " + e.getName() + " " + this.getStart() + ", " + this.getEnd() + 
                "\nType: " + this.type +
                "\nCracked: " + this.cracked +
                "\nContent: " + content;
    }
    
    // Reconstructs the line based on the given offset.
    // Used when the actual element object is overwritten in the script.
    // Method assumes that the line type won't change, just its element and content.
    protected void refreshLine(int offset) throws BadLocationException
    {
        this.e = script.document.getParagraphElement(offset);
        this.content = script.document.getText(this.getStart(), this.getEnd() - this.getStart());
        this.cracked = script.isCracked(e);
        
    }
    
    protected abstract int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, LineException, CrackingException, DivException;

    
    
    
    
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
        return getLine(target.script, target.getEnd());
    }
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  GETTERS & SETTERS  //////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public final int getStart()
    {
        return this.e.getStartOffset();
    }
    
    public final int getEnd()
    {
        return this.e.getEndOffset();
    }
    
    public final int getWidth() 
    {
        return width;
    }

    public final int getMargin() 
    {
        return margin;
    }

    public final int getCharLength() 
    {
        return charLength;
    }
    
    public final int getPadding() 
    {
        return padding;
    }
    
    protected final void setDisplayValues(int width, int margin, int charLength, int padding)
    {
        this.width = width;
        this.margin = margin;
        this.charLength = charLength;
        this.padding = padding;
    }
    
    public final boolean isEmpty()
    {
        return this.e == null;
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////  HTML  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Returns the HTML string for an existing line object.
    public String getHTML()
    {
        return createHTML(this.type, this.content, this.cracked);
    }
    
    // Creates an empty string to inject into a document.
    public static String createHTML(lineType type, String content, boolean cracked)
    {
        return "<p class=\"" + type + "\" data-cracked=\"" + cracked + "\">" + content + "</p>";
    }
    
    public static String createHTML(Line[] input)
    {
        String HTML = "";
        for(int i = 0; i < input.length; i++)
        {
            HTML = HTML + input[i].getHTML();
        }
        return HTML;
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