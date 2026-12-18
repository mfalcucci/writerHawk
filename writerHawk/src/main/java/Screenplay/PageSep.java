/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import java.io.IOException;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.html.HTML;

/**
 *
 * @author falcu
 */
public class PageSep extends ScreenplayElement 
{
    private int pageNum;
    // A page break consists of two elements.
    // The outer p-implied element, and the inner hr element.
    private Element inner;
    
    protected PageSep(Screenplay script, Element e) throws BadLocationException
    {
        Element outer;
        if(e.getName().equals("p-implied"))
        {
            outer = e;
            this.inner = e.getElement(0);
        }
        else
        {
            outer = e.getParentElement();
            this.inner = e;
        }
        super(script, outer);
    }
    
    private PageSep(Screenplay script, Element outer, Element inner)
    {
        super(script, outer);
        this.inner = inner;
        this.pageNum = Integer.parseInt((String) inner.getAttributes().getAttribute(HTML.Attribute.ID));
    }
    
    protected PageSep(Screenplay script, int pageNum)
    {
        super(script, false);
        this.pageNum = pageNum;
    }
    
    public int getPageNum()
    {
        return pageNum;
    }
    
    public String getHTML()
    {
        return "<hr ID=\"" + pageNum + "\"/>";
    }
    
    public static String createHTML(int pageNum)
    {
        return "<hr ID=\"" + pageNum + "\"/>";
    }
    
    // I'm still not convinced this line will ever be generated, but just in case.
    // Method is almost certainly wrong. But it will be obviously wrong, so picking it up
    // as a bug will be easy.
//    @Override
//    protected int paginateHelper(Pager page, Div input, int[][] inputLineLengths, int targetIndex) throws BadLocationException, IOException, LineException, Div.DivException
//    {
//        page.pageCount++;
//        page.resetLinesLeft();
//        return script.insertPageBreakBefore(input, page.pageCount);
//    }
}
