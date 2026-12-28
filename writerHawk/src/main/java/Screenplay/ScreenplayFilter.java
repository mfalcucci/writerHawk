/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.DocumentFilter;
import javax.swing.text.StyleContext;
import javax.swing.text.html.HTML;

/**
 *
 * @author thesu
 */
public class ScreenplayFilter extends DocumentFilter 
{
    Screenplay script;
    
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
        super.remove(fb, offset, length);
        updatePaging();
    }
    
    @Override
    public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException
    {
        System.out.println("Replacing!");
        
        // Check that you are replacing into an HTML element.
//        if(lineType.getType(script.document, offset) == lineType.ERROR)
//        {
//            // Experimenting: let's just make it an action line
//            //script.
//            
//            
//            return;
//        }
        
        
        
        super.replace(fb, offset, length, text, attrs);
        updatePaging();
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ///////////////////////////////  INTERNAL METHODS   ///////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    
    private void updatePaging()
    {
        // TODO: Start paginating from the page of the change, not the top.
        DefaultCaret caret = (DefaultCaret) script.textPane.getCaret();
        caret.setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        script.pager.depaginate();
        checkInvariants();
        script.pager.resetPager();
        script.pager.paginate();
        caret.setUpdatePolicy(DefaultCaret.UPDATE_WHEN_ON_EDT);
    }
    
    private void checkInvariants()
    {
        return;
    }
}
