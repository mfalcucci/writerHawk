/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.DocumentFilter;
import javax.swing.text.Element;
import javax.swing.text.Position;
import javax.swing.text.StyleContext;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.StyleSheet;

/**
 *
 * @author thesu
 */
public class ScreenplayFilter extends DocumentFilter 
{
    Screenplay script;
    boolean inserting = false;
    
    public ScreenplayFilter(Screenplay script)
    {
        this.script = script;
        super();
    }
    
    @Override
    public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException
    {
        System.out.println("Inserting!");
        super.insertString(fb, offset, string, attr);
        updatePaging();
    }
    
    @Override
    public void remove(DocumentFilter.FilterBypass fb, int offset, int length) throws BadLocationException
    {
        System.out.println("Removing!");
        
        // Are you trying to remove a page break?
        if(ScreenplayElement.isPageBreak(script.document.getParagraphElement(offset)))
        {
            int newOffset = script.document.getParagraphElement(offset).getStartOffset() - 1;
            length = offset - newOffset + 1;
            offset = newOffset;
        }
        
        // Are you trying to merge elements?
        // Grab the elements at both ends of the selection.
        HTMLDocument.BlockElement L = (HTMLDocument.BlockElement) script.document.getParagraphElement(offset);
        HTMLDocument.BlockElement R = (HTMLDocument.BlockElement) script.document.getParagraphElement(offset + length);
        if(L != R)
        {
            // THIS IS GRABBING THE COMPLETELY WRONG PART OF THE TEXT
            // It needs to grab everything in the R element EXCEPT what's selected. 
            // Also, still gotta figure out attributes. FML...
            //AttributeSet attrs = L.copyAttributes();
            //attrs = attrs.addAttributes((AttributeSet) script.document.getStyleSheet());
            StyleSheet sheet = script.document.getStyleSheet();
            
            
            fb.replace(offset, length, script.document.getText(offset, length), sheet.getRule(L.getAttributes().getAttribute(HTML.Attribute.CLASS).toString()));
        }
        else
            super.remove(fb, offset, length);
        
        // TO DO: Once this function gets figured out more, eventually transform this
        // into a logically equal but faster statement.
        if(script.document.getText(offset-1, 1).equals(" ") == true && length == 1)
            return;
        else
            updatePaging();
    }
    
    @Override
    public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException
    {
        System.out.println("Replacing!");
        
        // Gotta check if you're changing a line that was inserting via cracked, thus decracking it
        
        
        if(text.equals(" "))
        {
            fb.replace(offset, length, text, attrs);
            return;
        }
        
        
        
        super.replace(fb, offset, length, text, attrs);
        updatePaging();
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ///////////////////////////////  INTERNAL METHODS   ///////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    
    private void updatePaging() throws BadLocationException
    {
        // TODO: Start paginating from the page of the change, not the top.
        
        // Disable caret for now.
        DefaultCaret caret = (DefaultCaret) script.textPane.getCaret();
        caret.setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        
        // Remove page breaks, check for formatting errors.
        script.resetPager();
        script.pager.depaginate();
        checkInvariants();
        
        // Replace the page breaks. 
        script.textPane.setCaretPosition(script.pager.paginate());
        
        // Reenable caret, shift to correct position.
        caret.setUpdatePolicy(DefaultCaret.UPDATE_WHEN_ON_EDT);
    }
    
    private void checkInvariants()
    {
        return;
    }
}
