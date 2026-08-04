/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mywriter;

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
    // Returns the new end of the paragraph.
    public int paginate(Paragraph para)
    {
        // Calculate number of lines using greedy word wrapping.
        int totalLines = greedyWordWrap(para);

        if(linesLeft - totalLines < 0)
        {
            //System.out.println("Page break!");
            // This page cannot fit this paragraph. Crack the paragraph to make it fit.
            
            // Action line gets cracked in two, fitting as much as possible in the new line.
            
            // Slug line must be followed by the next paragraph on the same page, if such a paragraph exists.
            // NOTE: This should probably be handled by scriptInvariables, not paginate, though it may
            // become a paginate problem if it requires cracking.
            
            
            
            
            
            
            
            
            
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
        int totalLines = 1 + lineWidth[1];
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
    
}
