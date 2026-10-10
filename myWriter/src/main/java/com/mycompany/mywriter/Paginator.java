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
    private final HTMLDocument document;
    private int pageCount = 2;
    private int linesLeft;
    
    // Lines per page isn't a hard and fast rule irl. We assign a value only for computing.
    private int linesPerPage = 54;
    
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
        // Calculate number of lines in this paragraph using greedy word wrapping.
        int totalLines = greedyWordWrap(para);
        
        // Count up the lines of anything that must go with this paragraph.
        // Certain paragraph types require more actions than just counting the lines.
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
                        totalLines++;
                    }
                    // If character, depends on line after
                    // ***If paren, needs space for all of char plus paren plus one for dialog
                    // ***If dialog, needs space for char + one for dialog
                    case "Character":
                    {
                        totalLines += characterHelper(nextPara);
                    }
                    // If scene/paren/dialogue/transition, need space to contain all of it
                    // Crazy to do that anyways...
                    default:
                    {
                        totalLines += greedyWordWrap(nextPara);
                    }
                }
                
                break;
            }
            case "Action":
            {
                // Is there enough space for this line?
                if(linesLeft - totalLines < 0)
                {
                    try 
                    {
                        // Not enough space, crack the paragraph to fit as much as possible.
                        return crackParagraph(para);
                    } 
                    catch (CrackingException ex) 
                    {
                        System.getLogger(Paginator.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                }
                
                // There's enough space, no need to page break.
                linesLeft -= totalLines;
                return para.end + 1;
            }
            case "Character":
            {
                // Determine type of next elements
                // ***If paren, needs space for all of char plus paren plus one for dialog
                // ***If dialog, needs space for char + one for dialog
                totalLines = characterHelper(para, totalLines);
                break;
            }
            case "Dialogue":
            {
                // Crack dialogue to fit as much as possible into this page, if needed.
                // If dialogue is cracked, there needs to be a cont. character line in the next page.
                
                // Get character paragraph of dialogue, if it exists.
                int i = 2;
                Paragraph prev = new Paragraph(document, para.start - 1);
                while(i != 0)
                {
                    if(prev == null)
                        break;
                    
                    switch(prev.type)
                    {
                        case "Parenthetical":
                        {
                            i--;
                            break;
                        }
                        case "Dialogue":
                        {
                            i = 2;
                            break;
                        }
                        default: i = 0;
                    }
                }
                
                // Crack paragraph to fit as much as possible into this page, if needed.
                if(linesLeft - totalLines < 0)
                {
                    try 
                    {
                        // Crack paragraph.
                        int newParaStart = crackParagraph(para);
                        if(prev == null || !prev.type.equals("Character"))
                            return newParaStart; // No character line to insert, just return as normal.
                        
                        // Insert character line before the new paragraph with the "CONT" flag.
                        Paragraph newPara = new Paragraph(document, newParaStart); // Grab the new paragraph.
                        document.insertBeforeStart(newPara.e, "<p class=" + prev.type + " data-cracked=\"true\">" + prev.content + " (CONT.)</p>");
                        
                        // Return start of newly inserted character paragraph.
                        return para.end + 3;
                    } 
                    catch (CrackingException ex) 
                    {
                        System.getLogger(Paginator.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                }
                
                // There's enough space, no need to page break.
                linesLeft -= totalLines;
                return para.end + 1;
            }
        }
        
        if(totalLines > linesPerPage)
        {
            // It doesn't matter what type the paragraph is, it must be cracked.
            try 
            {
                return crackParagraph(para);
            } 
            catch (CrackingException ex) 
            {
                System.getLogger(Paginator.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
        else if(linesLeft - totalLines < 0)
        {
            // Not enough space! Insert a page break before the paragraph.
            return pageBreak(para, totalLines);
        }
            
        // There's enough space, no need to page break.
        linesLeft -= totalLines;
        return para.end + 1;
    }
    
    // Returns the total number of lines the given character paragraph needs,
    // including any parentheticals that may come after.
    private int characterHelper(Paragraph character, int characterLineCount) throws BadLocationException, IOException
    {
        // Grab the next paragraph.
        Paragraph nextPara = new Paragraph(document, character.end + 1); // Stupid variable, I apologize for it.

        // If the next paragraph is a parenthetical, we need space for all of it, plus one more.
        // If it's anything else, we just need one extra space.
        int nextCount = (nextPara.type.equals("Parenthetical")) ? greedyWordWrap(nextPara) + 1 : 1;

        return characterLineCount + nextCount;
    }
    
    // Returns the total number of lines the given character paragraph needs,
    // including any parentheticals that may come after.
    private int characterHelper(Paragraph character) throws BadLocationException, IOException
    {
        return characterHelper(character, greedyWordWrap(character));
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
        System.out.println("Page break!");
        // Insert the page break.
        document.insertBeforeStart(para.e, "<hr ID=\"" + pageCount + "\" data-spacer=\"" + linesLeft + "\"/>");

        // Prepare for next loop.
        pageCount++;
        linesLeft = linesPerPage - totalLines;
        return para.end + 1;
    }
    
    // Split the inputted paragraph to fit in the amount of lines left (the value saved in linesLeft)
    // Remove the original paragraph and replace it with the two cracked paragraphs, with a page break in between.
    // Return the start of the second paragraph.
    // TODO: throw error if this method is called with plenty of space left!
    private int crackParagraph(Paragraph para) throws BadLocationException, IOException, CrackingException
    {
        System.out.println("Cracking!");
        // Get length of given paragraph.
        int[] lineWidth = para.getTypeChar(para.type);

        // Split paragraph into words.
        String[] words = para.content.split("[ -]");
        
        // Get a string of all the words that can fit on the remaining lines left.
        // Calculate word wrapping manually by marching through each word.
        int endIndex = 0;
        int spaceLeft = lineWidth[0];
        for(int j = 0; j < words.length && linesLeft > 0; j++)
        {
            if(words[j].length() + 1 > spaceLeft)
            {
                // Newline
                spaceLeft = lineWidth[0] - words[j].length();
                linesLeft--;
            }
            else
            {
                spaceLeft -= words[j].length() + 1;
            }
            
            endIndex += words[j].length() + 1;
        }
        
        if(linesLeft > 0)
            throw new CrackingException("Paragraph " + para.start + " does not need cracking with " + linesLeft + " lines left!");
        
        // Split the contents of the paragraph into two.
        String firstParaContent = para.content.substring(0, endIndex);
        String secondParaContent = para.content.substring(endIndex);
        
        // Replace the current paragraph with our new, shorter firstPara.
        document.setOuterHTML(para.e, "<p class=" + para.type + " data-cracked=\"true\">" + firstParaContent + "</p>");
        
        // Grab the new, updated Paragraph element.
        para = new Paragraph(document, para.start);
        
        // Insert the second paragraph next to firstPara.
        // Use the data-cracked attribute to indicate this is a cracked paragraph.
        document.insertAfterEnd(para.e, "<p class=" + para.type + " data-cracked=\"true\">" + secondParaContent + "</p>");
        
        // Insert a page break next to firstPara.
        document.insertAfterEnd(para.e, "<hr ID=\"" + pageCount + "\" data-spacer=\"" + linesLeft + "\"/>");

        // Prepare for next loop.
        pageCount++;
        linesLeft = linesPerPage;
        
        System.out.println("Done cracking!");
        
        // Return the start of the second paragraph.
        return para.end + 3;
    }
    
    // Remove the page break at the given offset, and join the next paragraph
    // if it's a cracked paragraph.
    public void removePageBreak(int i) throws BadLocationException, IOException, CrackingException
    {
        // Remove the page break.
        document.removeElement(document.getParagraphElement(i));
        
        // Get previous para
        Paragraph prevPara = new Paragraph(document, i - 1);
        
        // Is previous para cracked?
        if(!Paragraph.isParagraphCracked(prevPara.e))
            return;
        
        System.out.println("Decracking!");
        // Get next para (check that it's the same as the prev para)
        // (And deal with dialogue edge case)
        Paragraph nextPara = new Paragraph(document, i);
        
        if(!prevPara.type.equals("Dialogue") && !prevPara.type.equals(nextPara.type))
        {
            throw new CrackingException("Paragraph " + prevPara.start + " listed as cracked but does not match counterpart!");
        }
        else if(prevPara.type.equals("Dialogue") && !prevPara.type.equals(nextPara.type))
        {
            // nextPara is probably a character line. Delete it.
            document.removeElement(document.getParagraphElement(i));
            nextPara = new Paragraph(document, i);
            
            if(!prevPara.type.equals(nextPara.type))
            {
                // nextPara is probably a paragraph line. Delete it.
                document.removeElement(document.getParagraphElement(i));
                nextPara = new Paragraph(document, i);
                
                if(!prevPara.type.equals(nextPara.type))
                    throw new CrackingException("Paragraph " + prevPara.start + " listed as cracked but does not match counterpart!");
            }
        }
        
        // Update prevPara with the content of nextPara appended to it.
        document.setOuterHTML(prevPara.e, "<p class=" + prevPara.type + ">" + prevPara.content + nextPara.content + "</p>");
        
        document.removeElement(document.getParagraphElement(nextPara.start));
        
        return;
    }

    public static class CrackingException extends Exception 
    {
        public CrackingException(String string) 
        {
            super(string);
        }
    }
}