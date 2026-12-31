package Screenplay;


import Screenplay.Div.DivException;
import Screenplay.Line.LineException;
import static Screenplay.ScreenplayElement.*;
import java.io.File;
import java.io.IOException;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import mfal.writerhawk.WriterHawk;
import mfal.writerhawk.text2Html;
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
    public Pager pager;
    
    public Screenplay(javax.swing.JTextPane textPane, String htmlFileText)
    {
        this.textPane = textPane;
        this.document = (HTMLDocument) textPane.getDocument();
        try 
        {
            // Set the textPane to the file text.
            this.textPane.setText(htmlFileText);
            
            // Add our script styles to the document.
            this.document.getStyleSheet().addRule(WriterHawk.readFileToString(new File("displayStyleSheet.css")));
            
            // Add our ScreenplayFilter to the document.
            this.document.setDocumentFilter(new ScreenplayFilter(this));
            
        } 
        catch(IOException ex) 
        {
            System.getLogger(Screenplay.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        this.pager = new Pager(this, textPane.getCaretPosition());
    }
    
    // Constructs a Screenplay using the default Screenplay template.
    public Screenplay(javax.swing.JTextPane textPane) throws IOException
    {
        this(textPane, WriterHawk.readFileToString(new File("defaultScreenplayTemplate.html")));
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////  SCREENPLAY METHODS   ///////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Updates a given line on the document to have the inputted new content.
    // newContent will NOT be formatted in HTML.
    public void updateLine(Line target, String newContent, boolean cracked) throws BadLocationException, IOException, LineException
    {
        int start = target.getStart();
        document.setOuterHTML(target.e, Line.createHTML(target.type, newContent, cracked));
        target.refreshLine(start);
    }
    
    // Updates the given div on the document to have the new inputted lines.
    // Returns an updated Div object.
    public void updateDiv(Div target, Line[] newDivLines) throws BadLocationException, IOException, ScreenplayElementException
    {
        document.setInnerHTML(target.e, Line.createHTML(newDivLines));
        target.refreshDiv();
    }
    
    // Inserts a page break before the target line.
    // Returns the new end offset of the target.
    public int insertPageBreakBefore(Line target, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertBeforeStart(target.e, PageSep.createHTML(pageNum));
        return target.e.getEndOffset(); // I'm not sure if the offset will change because of the addition.
    }
    
    // Inserts a page break before the target div. 
    // Returns the new end offset of the target.
    public int insertPageBreakBefore(Div target, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertBeforeStart(target.e, PageSep.createHTML(pageNum));
        return target.e.getEndOffset(); // I'm not sure if the offset will change because of the addition.
    }
    
    
    
    
    // Inserts a page break and the start of the next page after target.
    // Inputs are a target line, an empty line with the new content, and a page number.
    // Returns the start of the new page.
    public int insertPageBreakAfter(Line target, Line newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, PageSep.createHTML(pageNum) + newContent.getHTML());
        return target.getEnd();
    }
    
    // Inserts a page break and the start of the next page after target.
    // Inputs are a target div, an empty line with the new content, and a page number.
    // Returns the start of the new page.
    public int insertPageBreakAfter(Div target, Line newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, PageSep.createHTML(pageNum) + newContent.getHTML());
        return target.getEnd();
    }
    
    public int insertPageBreakAfter(Div target, Div newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, PageSep.createHTML(pageNum) + newContent.getHTML());
        return target.getEnd();
    }
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ///////////////////////////////  INTERNAL  METHODS  ///////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    public void resetPager()
    {
        this.pager = new Pager(this, textPane.getCaretPosition());
    }
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Returns the numbers of page breaks before the offset.
    public int getNumOfPageBreaks(int offset)
    {
        // March through every element in the document, looking for pagebreaks.
        Element body = document.getDefaultRootElement().getElement(1);
        int i = 0;
        int output = 0;
        while(i < body.getElementCount() - 1 && body.getElement(i).getStartOffset() < offset)
        {
            if(body.getElement(i).getName().equals("p-implied"))
                output++;
            
            i++;
        }
        
        return output;
    }
    
}
