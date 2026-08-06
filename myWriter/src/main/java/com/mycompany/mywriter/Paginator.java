/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mywriter;

import java.io.IOException;
import javax.swing.text.BadLocationException;
import javax.swing.text.html.HTMLDocument;

/**
 *
 * @author thesu
 */
public class Paginator 
{
    private HTMLDocument document;
    private int pageCount = 2;
    private int linesLeft;
    
    // Lines per page isn't a hard and fast rule irl. We assign a value only for computing.
    private final int linesPerPage = 54;
    
    public Paginator(HTMLDocument doc)
    {
        this.document = doc;
        this.linesLeft = linesPerPage;
    }
    
    public Paginator(HTMLDocument doc, int numOfLinesLeft)
    {
        this.document = doc;
        this.linesLeft = numOfLinesLeft;
    }
    
    
    // Calculate how the inputted paragraph will affect the paging of the document.
    // Insert a page break if needed, breaking up or moving around the element as needed.
    // Returns the start offset of the next paragraph.
    public int paginate(Paragraph para) throws BadLocationException, IOException
    {
        // Calculate number of lines using greedy word wrapping.
        int totalLines = greedyWordWrap(para);
        
        // Our next action depends on the paragraph type.
        switch(para.type)
        {
            case "Scene":
            {
                // Our next action depends on the next element as well.
                // Determine type of next element.
                Paragraph nextPara = new Paragraph(document, para.end + 1);
                switch(nextPara.type)
                {
                    // If action, only needs one spare line.
                    case "Action":
                    {
                        if(linesLeft - totalLines < 1)
                            // Not enough space! Insert a page break before the paragraph.
                            return pageBreak(para, totalLines);
                        else
                        {
                            // There's enough space, no need to page break.
                            linesLeft -= totalLines;
                            return para.end + 1;
                        }
                    }
                    // If character, depends on line after
                    // ***If paren, needs space for all of char plus paren plus one for dialog
                    // ***If dialog, needs space for char + one for dialog
                    case "Character":
                    {
                        // 3 cases
                        // 1: scene>char>paren :: need lines for scene+char+paren+1
                        // 2: scene>char>dialog :: need lines for scene+char+1
                        // 3: scene>char>other :: need lines for scene+char+1

                        // Grab the next paragraph, get its line count only if it is a parenthetical.
                        Paragraph nextNextPara = new Paragraph(document, para.end + 1); // Stupid variable, I apologize for it.
                        int nextNextCount = (nextNextPara.type.equals("Parenthetical")) ? greedyWordWrap(nextNextPara) : 0;
                        
                        // Scene needs enough space for itself, the character line after it, the parenthetical or dialogue
                        
                        totalLines = totalLines + greedyWordWrap(nextPara) + nextNextCount + 1;
                        
                        
                        // FINISH THIS BIT
                    }
                    // If scene/paren/dialogue/transition, need space to contain all of it
                    // Crazy to do that anyways...
                    default:
                    {
                        
                    }
                }

                
                
                
                
                
                
                // If there's enough space, no page break before scene.
                // Otherwise, page break, don't crack paragraph
            }
            case "Action":
            {
                // Crack paragraph to fit as much as possible into this page, if needed.
            }
            case "Character":
            {
                // Determine type of next elements
                // ***If paren, needs space for all of char plus paren plus one for dialog
                // ***If dialog, needs space for char + one for dialog
                
                // If there's enough space, no page break before character
                // Otherwise, page break, don't crack paragraph
            }
            case "Parenthetical":
            {
                // There needs to be enough space for all of paren, no cracking.
            }
            case "Dialogue":
            {
                // Crack dialogue to fit as much as possible into this page, if needed.
                // If dialogue is cracked, there needs to be a cont. character line in the next page.
            }
            case "Transition":
            {
                // There needs to be enough space for all of transition, no cracking.
            }
            default:
            {
                // Unknown type? Throw an error, I guess.
            }
        }
        
        
        
        
        if(linesLeft - totalLines)

        if(linesLeft - totalLines < 0)
        {
            //System.out.println("Page break!");
            // This page cannot fit this paragraph. Crack the paragraph to make it fit.
            
            // Action line gets cracked in two, fitting as much as possible in the new line.
            
            // Slug line must be followed by the next paragraph on the same page, if such a paragraph exists.
            // OR: Slug line must have 2 lines after it, minimum. So linesLeft - totalLines > 1
            // NOTE: This should probably be handled by scriptInvariables, not paginate, though it may
            // become a paginate problem if it requires cracking.
            
            // Character, parenthetical, and dialogue lines cannot be seperated.
            // But dialogue lines can be cracked
            // Cracking dialogue requires putting in a "cont" character line.
            
            // Transition lines never get cracked. If they don't fit, they get skipped.
            
            
            
            
            
            
            
            
            
            // Either split the paragraph in two, or shift the entire
            // paragraph and connecting elements to the next page.

            // Insert the page break.
            document.insertBeforeStart(para.e, "<hr ID=\"" + pageCount + "\" data-spacer=\"" + linesLeft + "\"/>");

            // Prepare for next loop.
            pageCount++;
            linesLeft = linesPerPage - totalLines;
        }
        else
        {
            linesLeft -= totalLines;
        }
        
        
        
        
        
        
        
        // This value may need changing, depending on how the page break/document stuff works.
        return para.end + 1;
    }
    
    // Calculate how many lines a paragraph will take using greedy word wrapping.
    // Return the number of lines.
    private int greedyWordWrap(Paragraph para)
    {
        // Get length of given paragraph.
        int[] lineWidth = para.getTypeChar(para.type);

        // Split paragraph into words.
        String[] words = para.content.split("[ -]");

        // Get the total number of lines the paragraph consists of.
        // Calculate word wrapping manually by marching through each word.
        int spaceLeft = lineWidth[0];
        int totalLines = 1 + lineWidth[1]; //lineWidth[1] is the offset of the line.
        for(int j = 0; j < words.length; j++)
        {
            if(words[j].length() + 1 > spaceLeft)
            {
                // Newline
                spaceLeft = lineWidth[0] - words[j].length();
                totalLines++;
            }
            else
            {
                spaceLeft -= words[j].length() + 1;
            }
        }
        
        return totalLines;
    }
    
    // Helper function to actually insert a page break.
    // Rreturns the start of the next paragraph.
    private int pageBreak(Paragraph para, int totalLines) throws BadLocationException, IOException
    {
        // Insert the page break.
        document.insertBeforeStart(para.e, "<hr ID=\"" + pageCount + "\" data-spacer=\"" + linesLeft + "\"/>");

        // Prepare for next loop.
        pageCount++;
        linesLeft = linesPerPage - totalLines;
        return para.end + 1;
    }
    
}
