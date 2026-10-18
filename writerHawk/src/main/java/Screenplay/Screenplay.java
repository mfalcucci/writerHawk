package Screenplay;


import Screenplay.Div.DivException;
import Screenplay.Line.LineException;
import java.io.IOException;
import javax.swing.text.BadLocationException;
import javax.swing.text.html.HTMLDocument;
import mfal.writerhawk.WriterHawk;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author falcu
 */
// Describes what's displayed on a jTextPane object, specifically in the case of
// the main writing frame. Deals with paging, formatting, resizing, etc.
public class Screenplay 
{
    public HTMLDocument document;
    public javax.swing.JTextPane textPane;
    
    public Screenplay(javax.swing.JTextPane textPane)
    {
        this.textPane = textPane;
        this.document = (HTMLDocument) textPane.getDocument();
        this.document.getStyleSheet().addRule(WriterHawk.readFileToString("displayStyleSheet.css"));
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  METHODS  //////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Updates a given line on the document to have the inputted new content.
    // newContent will NOT be formatted in HTML.
    // Returns an updated Line object.
    public Line updateLine(Line target, String newContent) throws BadLocationException, IOException, LineException
    {
        int start = target.start;
        document.setOuterHTML(target.e, Line.createHTML(target.type, newContent));
        return Line.getLine(this, start); // Potentially memory leaky, since it creates a new object instead of updating the old one.
    }
    
    // Updates the given div on the document to have the new inputted lines.
    // Returns an updated Div object.
    public Div updateDiv(Div target, Line[] newDivLines) throws BadLocationException, IOException, LineException, DivException
    {
        int start = target.start;
        document.setInnerHTML(target.e, Line.createHTML(newDivLines));
        return new Div(this, start); // Potentially memory leaky, since it creates a new object instead of updating the old one.
    }
    
    // Inserts a page break before the target line.
    // Returns the new end offset of the target.
    public int insertPageBreakBefore(Line target, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertBeforeStart(target.e, "<hr ID=\"" + pageNum + "\"/>");
        return target.e.getEndOffset(); // I'm not sure if the offset will change because of the addition.
    }
    
    // Inserts a page break before the target div. 
    // Returns the new end offset of the target.
    public int insertPageBreakBefore(Div target, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertBeforeStart(target.e, "<hr ID=\"" + pageNum + "\"/>");
        return target.e.getEndOffset(); // I'm not sure if the offset will change because of the addition.
    }
    
    
    
    
    // Inserts a page break and the start of the next page after target.
    // Inputs are a target line, an empty line with the new content, and a page number.
    // Returns the start of the new page.
    public int insertPageBreakAfter(Line target, Line newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, "<hr ID=\"" + pageNum + "\"/>" + newContent.getHTML());
        return target.end;
    }
    
    // Inserts a page break and the start of the next page after target.
    // Inputs are a target div, an empty line with the new content, and a page number.
    // Returns the start of the new page.
    public int insertPageBreakAfter(Div target, Line newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, "<hr ID=\"" + pageNum + "\"/>" + newContent.getHTML());
        return target.end;
    }
    
    public int insertPageBreakAfter(Div target, Div newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, "<hr ID=\"" + pageNum + "\"/>" + newContent.getHTML());
        return target.end;
    }
    
    
    
    
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    
}
