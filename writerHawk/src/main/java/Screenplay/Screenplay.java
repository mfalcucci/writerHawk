package Screenplay;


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
        document.setOuterHTML(target.e, wrapHTML(target.type, newContent));
        return Line.getLine(this, target.e); // Potentially memory leaky, since it creates a new object instead of updating the old one.
    }
    
    // Inserts a page break and the start of the next page after target.
    public int insertPageBreakAfter(Line target, String newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        String pageBreakHTML = "<hr ID=\"" + pageNum + "\"/>";
        String contentHTML = wrapHTML(target.type, newContent);
        document.insertAfterEnd(target.e, pageBreakHTML + contentHTML);
        return target.end;
    }
    
    
    
    
    public int insertPageBreakBefore(Div target, int pageNum) throws BadLocationException, IOException, LineException
    {
        String pageBreakHTML = "<hr ID=\"" + pageNum + "\"/>";
        document.insertBeforeStart(target.e, pageBreakHTML);
        return target.e.getEndOffset(); // I'm not sure if the offset will change because of the addition.
    }
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    private String wrapHTML(lineType type, String content)
    {
        return "<p class=\"" + type + "\">" + content + "</p>";
    }
}
