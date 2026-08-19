/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mywriter;

import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;

/**
 *
 * @author mfalcucci
 */

// Stores relevant information for a given paragraph element.
public class Paragraph 
{
    public final int start;
    public final int end;
    public final String type;
    public final String content;
    public final Element e;
    
    public Paragraph(javax.swing.JTextPane textPane, int offset) throws BadLocationException
    {
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        this(document, offset);
    }
    
    public Paragraph(HTMLDocument document, int offset) throws BadLocationException     
    {
        this.e = document.getParagraphElement(offset);
        this.start = e.getStartOffset();
        this.end = e.getEndOffset() - 1;
        this.type = getParagraphType(e);
        this.content = document.getText(start, end - start);
    }
    
    // Gets the type of paragraph at the given offset.
    public static String getParagraphType(javax.swing.JTextPane textPane, int offset)
    {
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        
        // Stupid code snippit translation:
        // In the document, get the paragraph at the offset, and get the class of that paragraph.
        try
        {
            return document.getParagraphElement(offset).getAttributes().getAttribute(HTML.Attribute.CLASS).toString();
        }
        catch (NullPointerException ex)
        {
            // This can sometimes occur if there's no paragraph elements in the body text.
            return null;
        }
    }
    
    // Gets the type of paragraph at the given offset.
    public static String getParagraphType(Element e)
    {
        try
        {
            return e.getAttributes().getAttribute(HTML.Attribute.CLASS).toString();
        }
        catch (NullPointerException ex)
        {
            // This can sometimes occur if there's no paragraph elements in the body text.
            return null;
        }
    }
    
    // Returns if the given paragraph is cracked or not.
    public static boolean isParagraphCracked(Element e)
    {
        try
        {
            return Boolean.parseBoolean((String) e.getAttributes().getAttribute("data-cracked"));
        }
        catch (NullPointerException ex)
        {
            // This happens when the paragraph has no data-cracked attribute. So it isn't cracked.
            return false;
        }
    }
    
    // Return the character length and line offset for the given paragraph type.
    // The line offset is how many lines after the paragraph the type will take.
    // Return the values as an array; the first element is the line length, the second is the offset.
    public static int[] getTypeChar(String type)
    {
        switch(type)
        {
            case "Scene":
                return new int[]{sceneChar, 1};

            case "Action":
                return new int[]{actionChar, 1};

            case "Character":
                return new int[]{characterChar, 1};

            case "Parenthetical":
                return new int[]{parenChar, 0};

            case "Dialogue":
                return new int[]{dialogueChar, 0};

            case "Transition":
                return new int[]{transitionChar, 1};
                
            case "PageSep":
                return new int[]{0, 0};
            default:
                return new int[]{-1, -1};
        }
    }
    
    // Constant values for screenplay formatting. Values are given in points.
    public static final int actionWidth = 60;
    public static final int dialogueWidth = 43;
    public static final int sceneWidth = 60;
    public static final int characterWidth = 35;
    public static final int parenWidth = 20;
    public static final int transitionWidth = 60;
    public static final int pageNumberWidth = 60;

    
    public static final int actionMargin = 0;
    public static final int dialogueMargin = 6;
    public static final int sceneMargin = 0;
    public static final int characterMargin = 12;
    public static final int parenMargin = 0;
    public static final int transitionMarginLeft = 45;
    public static final int pageNumberMarginLeft = 45;
    
    // Constant values for how many characters go in a single line.
    public static final int actionChar = 60;
    public static final int dialogueChar = 37;
    public static final int sceneChar = 60;
    public static final int characterChar = 35;
    public static final int parenChar = 20;
    public static final int transitionChar = 15;
    public static final int pageNumberChar = 15;
}
