package Screenplay;


import Screenplay.Div.DivException;
import Screenplay.Line.LineException;
import static Screenplay.ScreenplayElement.*;
import java.io.File;
import java.io.IOException;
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
    
    public Screenplay(javax.swing.JTextPane textPane)
    {
        this.textPane = textPane;
        this.document = (HTMLDocument) textPane.getDocument();
        try 
        {
            this.document.getStyleSheet().addRule(WriterHawk.readFileToString(new File("displayStyleSheet.css")));
        } 
        catch (IOException ex) 
        {
            System.getLogger(Screenplay.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        this.pager = new Pager(this);
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  SCREENPLAY METHODS METHODS  ///////////////////////////////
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
        return target.getEnd();
    }
    
    // Inserts a page break and the start of the next page after target.
    // Inputs are a target div, an empty line with the new content, and a page number.
    // Returns the start of the new page.
    public int insertPageBreakAfter(Div target, Line newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, "<hr ID=\"" + pageNum + "\"/>" + newContent.getHTML());
        return target.getEnd();
    }
    
    public int insertPageBreakAfter(Div target, Div newContent, int pageNum) throws BadLocationException, IOException, LineException
    {
        document.insertAfterEnd(target.e, "<hr ID=\"" + pageNum + "\"/>" + newContent.getHTML());
        return target.getEnd();
    }
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  INTERNAL METHODS METHODS  ///////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    public void resetPager()
    {
        pager = new Pager(this);
    }
    
    public void paginateTest()
    {
        Element body = this.document.getDefaultRootElement().getElement(1);
        if(body.getElementCount() < 1)
        {
            // Nothing in the script!
            return;
        }
        
        int i = body.getElement(0).getStartOffset() + 1;
        while(i < this.document.getLength())
        {
            //Element e = this.document.getParagraphElement(i);
            try
            {
                ScreenplayElement e = getScreenplayElement(this, this.document.getParagraphElement(i));
                
                if(e instanceof Line line)
                    i = this.pager.paginate(line);
                else if(e instanceof Div div)
                    i = this.pager.paginate(div, false);
                else
                    i = e.getEnd();
            }
            catch (BadLocationException | IOException ex) 
            {
                System.getLogger(text2Html.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                i = this.document.getParagraphElement(i).getEndOffset();
            }
            catch (ScreenplayElementException ex)
            {
                System.getLogger(text2Html.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                i++;
            }
            catch (NullPointerException ex)
            {
                // This probably means that the given offset is "in-between" elements and should be ignored.
                // Should probably change the constructors to throw a lineException and catch that instead, but
                // I need to check what else throws a line exception.
                i = this.document.getParagraphElement(i).getEndOffset();
            }
            
//            try 
//            {
//                if(e.getParentElement().getName().equals("div"))
//                {
//                    Div curr = new Div(this, e);
//                    i = this.pager.paginate(curr, false);
//                }
//                else
//                {
//                    Line curr = Line.getLine(this, e);
//                    i = this.pager.paginate(curr);
//                }
//            } 
//            catch (BadLocationException | LineException | IOException | DivException ex) 
//            {
//                System.getLogger(text2Html.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
//                i = e.getEndOffset();
//            }
//            catch (NullPointerException ex)
//            {
//                // This probably means that the given offset is "in-between" elements and should be ignored.
//                // Should probably change the constructors to throw a lineException and catch that instead, but
//                // I need to check what else throws a line exception.
//                i = e.getEndOffset();
//            }
        }
    }
    
    
    
    public void depaginate() throws BadLocationException, IOException, ScreenplayElementException
    {
        for(int i = 2; i < pager.pageCount; i++)
        {
            Element pageBreak = document.getElement(document.getDefaultRootElement(), HTML.Attribute.ID, i);
            
            // Get the lines on either side of the page break.
            ScreenplayElement left = getScreenplayElement(this, document.getParagraphElement(pageBreak.getStartOffset() - 1));
            ScreenplayElement right = getScreenplayElement(this, document.getParagraphElement(pageBreak.getEndOffset()));
            
            // Remove the page break.
            document.removeElement(pageBreak);
            
            // Is the right line cracked? If not, nothing else is needed.
            if(!right.isCracked())
                continue;
            
            // Join the two ScreenplayElements based on their composition.
            if(left instanceof Line L && right instanceof Line R)
                lineXline(L, R);
            else if(left instanceof Div L && right instanceof Line R)
                divXline(L, R);
            else if(left instanceof Div L && right instanceof Div R)
                divXdiv(L, R);
            else if(left instanceof Line L && right instanceof Div R)
            {
                // This isn't possible? Throw an error.
                throw new ScreenplayElementException("Error found in depagination: A line can be cracked into a div!");
            }
            
            // TODO: ADD A TRY CATCH HERE FOR SCREENPLAYEXCEPTIONS!
            Pick up here;
            // If so, join it with the left line
            // ***Does the cracked line type on the right match the left line type?
            // ***If not, that's an... error? Could also ignore it.
            // ***Append the right line content to the left line
            
            
            // Cases, where right line is cracked
            // line X line
            // *** Easy. Just append right to left, delete right
            // line X div
            // *** Not possible? Log an error and move on.
            // div X line
            // *** append line content to div, remove line, move on
            // div X div
            // *** find the line in RDiv that is cracked.
            // *** append to final line in LDiv
            // *** append every other element in RDiv to LDiv (maybe use the literal elements?)
            // *** remove RDiv, move on.
        }
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    private void lineXline(Line left, Line right) throws ScreenplayElementException, BadLocationException, IOException
    {
        // Check that the two lines match types.
        if(left.type != right.type)
            // Can't happen. Throw an error, but it may get ignored.
            throw new ScreenplayElementException("Line X Line type mismatch on depagination!");
        
        // Append the right line's contents to the left line.
        String newContent = left.content + right.content;
        updateLine(left, newContent, false);
        
        // Delete the right line.
        document.removeElement(right.e);
    }
    
    private void divXline(Div left, Line right) throws ScreenplayElementException, BadLocationException, IOException
    {
        int i = left.getCrackedLineIndex();

        // Confirm that the cracked element in div matches the right line.
        if(left.lines[i].type != right.type)
            // Can't happen. Throw an error, but it may get ignored.
            throw new ScreenplayElementException("Div X Line type mismatch on depagination!");
        
        // Append the right line's content to the cracked line in the left div.
        String newContent = left.lines[i].content + right.content;
        left.lines[i].content = newContent;
        updateDiv(left, left.lines);
        
        // Delete the right line.
        document.removeElement(right.e);
    }
    
    private void divXdiv(Div left, Div right) throws ScreenplayElementException, BadLocationException, IOException
    {
        int leftIndex = left.lines.length - 1; // By necessity, the last line in the div must be the cracked one.
        int rightIndex = right.getCrackedLineIndex();
        
        // Confirm that the cracked element in div matches the right line.
        if(left.lines[leftIndex].type != left.lines[leftIndex].type)
            // Can't happen. Throw an error, but it may get ignored.
            throw new ScreenplayElementException("Div X Div type mismatch on depagination!");
        
        // Append the right line's content to the cracked line in the left div.
        String newContent = left.lines[leftIndex].content + left.lines[rightIndex].content;
        left.lines[leftIndex].content = newContent;
        
        // Combine the lines array in the left and right div, starting from but not including the cracked line in the right div.
        Line[] newDivLines = new Line[left.lines.length + right.lines.length - rightIndex - 1];
        System.arraycopy(left.lines, 0, newDivLines, 0, left.lines.length);
        if(rightIndex + 1 < right.lines.length) // Ensures that the right cracked line was not the last line in the div.
            System.arraycopy(right.lines, rightIndex + 1, newDivLines, left.lines.length + 1, right.lines.length - rightIndex - 1);
        
        // Update the left div, and delete the right div.
        updateDiv(left, newDivLines);
        document.removeElement(right.e);
    }
}
