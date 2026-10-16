/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import java.io.IOException;
import java.util.Arrays;
import static java.util.Arrays.copyOf;
import javax.swing.text.BadLocationException;


/**
 *
 * @author falcu
 */
// Handles the page count and page breaks of a screenplay object. 
public class Pager 
{
    private Screenplay script;
    private int pageCount = 1;
    private int linesLeft;
    
    // 54 lines per page isn't a hard and fast rule irl. We assign a value only for computing. 
    private final int linesPerPage = 5;
    
    public Pager(Screenplay script)
    {
        this.script = script;
        linesLeft = linesPerPage;
    }
    
    public Pager(Screenplay script, int numOfLinesLeft)
    {
        this.script = script;
        linesLeft = numOfLinesLeft;
    }
    
    // Analyzing a single line of the given script. Determines how many lines the line
    // uses, how many are left in the page, and if any page breaks are neccessary.
    // If a page break is needed, it will add one, cracking the line when possible.
    // Input is a line that could either be an action line, or a transition line.
    // Returns the offset of the next paragraph.
    public int paginate(Line input) throws BadLocationException, IOException, Line.LineException
    {
        // Calculate how many lines this line will use.
        int inputLineCount = greedyWordWrap(input);
        
        // Determine if the current page can fit the input
        if(linesLeft - inputLineCount >= 0)
        {
            // *** If it can, update the running total and return the end offset
            linesLeft -= inputLineCount;
            return input.end;
        }
        
        // If there's not enough space, a new page is needed. Crack the input.
        String[] contents;
        try 
        {
            contents = crackLineContent(input, linesLeft);
        } 
        catch (CrackingException ex) 
        {
            System.getLogger(Pager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            linesLeft -= inputLineCount;
            return input.end;
        }
        
        // Update the contents of the target line to the first half of the crack.
        script.updateLine(input, contents[0]);
        
        // Create the new page with the second half of the crack.
        pageCount++;
        linesLeft = linesPerPage;
        Line newContent = Line.createEmptyLine(script, input.type, contents[1]);
        return script.insertPageBreakAfter(input, newContent, pageCount);
    }
    
    
    
    public int paginate(Div input) throws BadLocationException, IOException, Line.LineException, Div.DivException
    {
        // Calculate how many lines the entire div will use.
        int inputLineLengths[] = greedyWordWrap(input);
        
        // Determine if the current page can fit the input.
        // March through the div, subtracting each line length from linesLeft.
        // If a page break is needed, it will be needed at the targetIndex line.
        int targetIndex = 0;
        while(targetIndex < input.lines.length && linesLeft > 0) // Divs have an extra line of padding. So, linesLeft must be greater than zero, not equal to.
        {
            linesLeft -= inputLineLengths[targetIndex];
            targetIndex++;
        }
        
        if(linesLeft > 0)
            return input.end;
        
        // There aren't enough lines. A new page is needed.
        // Break will happen at target index.
        targetIndex--;
        linesLeft += inputLineLengths[targetIndex];
        
        
        int output;
        pageCount++;
        try
        {
            switch (input.lines[targetIndex].type)
            {
                case DIALOGUE:
                {
                    // Crack the target dialogue in two
                    // We must add back in the target line length to linesLeft, since it got subtracted earlier.
                    String[] contents = crackLineContent(input.lines[targetIndex], linesLeft);
                    
                    // We must create two new divs: leftDiv, and rightDiv.
                    // Start with getting the rightDiv's lines.
                    Line[] rightDivLines;
                    int i = 0;
                    
                    // Determine if the starting character line needs porting over.
                    if(input.lines[0].type == lineType.CHAR)
                    {
                        rightDivLines = new Line[input.lines.length - targetIndex + 1];
                        rightDivLines[0] = input.lines[0];
                        i++;
                    }
                    else
                    {
                        rightDivLines = new Line[input.lines.length - targetIndex];
                    }
                    
                    // Add the right half of the cracked dialogue line to the right div.
                    rightDivLines[i] = Line.createEmptyLine(script, lineType.DIALOGUE, contents[1]);
                    i++;
                    // Copy the remainder of the input lines into rightDivLines.
                    System.arraycopy(input.lines, targetIndex + 1, rightDivLines, i, rightDivLines.length - i);
                    
                    // Update the input div to end at the target input with new content
                    Line[] leftDivLines = copyOf(input.lines, targetIndex + 1);
                    leftDivLines[targetIndex] = Line.createEmptyLine(script, lineType.DIALOGUE, contents[0]);
                    input = script.updateDiv(input, leftDivLines);
                    
                    // Actually create an empty Div object for the right div.
                    Div newDiv = Div.createEmptyDiv(script, rightDivLines);
                    
                    // Insert page break and new empty div.
                    output = script.insertPageBreakAfter(input, newDiv, pageCount);
                    break;
                }
                case ACTION:
                {
                    // Crack the action line in two.
                    // We must add back in the target line length to linesLeft, since it got subtracted earlier.
                    String[] contents = crackLineContent(input.lines[targetIndex], linesLeft);
                    
                    // Update the target line.
                    script.updateLine(input.lines[targetIndex], contents[0]);
                    
                    // Add a page break and new line after the input div.
                    Line newContent = Line.createEmptyLine(script, input.lines[targetIndex].type, contents[1]);
                    output = script.insertPageBreakAfter(input, newContent, pageCount);
                    break;
                }
                default:
                {
                    output = script.insertPageBreakBefore(input, pageCount);
                }
            }
        }
        catch (CrackingException ex)
        {
            // Div didn't need cracking in the end.
            System.getLogger(Pager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            while(targetIndex < inputLineLengths.length) // I suspect this may be wrong.
            {
                linesLeft -= inputLineLengths[targetIndex];
                targetIndex++;
            }
            
            return input.end;
        }
        
        linesLeft = linesPerPage;
        return output;
    }
    
    
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Calculate how many lines a Line will take using greedy word wrapping.
    // Return the number of lines.
    private int greedyWordWrap(Line input)
    {
        // Split paragraph into words.
        String[] words = input.content.split("[ -]");

        // Get the total number of lines the paragraph consists of.
        // Calculate word wrapping manually by marching through each word.
        int spaceLeft = input.getCharLength();
        int totalLines = 1 + input.getPadding();
        for(int j = 0; j < words.length; j++)
        {
            // If the word is bigger than the amount of space left:
            if(1 + words[j].length() > spaceLeft)
            {
                // Needs a new line, put the current word on that line.
                spaceLeft = input.getCharLength() - words[j].length();
                totalLines++;
            }
            else
            {
                spaceLeft -= words[j].length() + 1;
            }
        }
        
        return totalLines;
    }
   
    
    // Calculate the number of lines each Line object in the input div will take.
    // Return an array of the number of needed lines for each Line.
    private int[] greedyWordWrap(Div input)
    {
        int[] output = new int[input.lines.length]; // All divs have a padding of at least one.
        for(int i = 0; i < input.lines.length; i++)
        {
            output[i] = greedyWordWrap(input.lines[i]);
        }
        
        return output;
    }
    
    
    // Crack the content of a line in two, depending on how many lines are needed.
    // Returns an array of Strings. The first value is the first half of the line's content,
    // the second half is the remainder.
    private String[] crackLineContent(Line input, int numOfLines) throws CrackingException
    {
        // Split paragraph into words.
        String[] words = input.content.split("[ -]");
        
        // Get all the content from input that can fit on numOfLines
        int prev = 0;
        int splitIndex = 0;
        int spaceLeft = input.getCharLength();
        for(int i = 0; numOfLines > 0 && i < words.length; i++)
        {
            // If the word is bigger than the amount of space left:
            if(1 + words[i].length() > spaceLeft)
            {
                // Needs a new line, put the current word on that line.
                spaceLeft = input.getCharLength() - words[i].length();
                numOfLines--;
            }
            else
            {
                spaceLeft -= words[i].length() + 1;
                
            }
            // We want to keep track of where in the input's contents we are so that
            // we know where to crack the content into two (unequal) halves.
            // But, with this algorithim, the last processed word will be the first word
            // on the line that can't exist. So, each loop, we add the previous word's length
            // to the split index, and record the current loop's word to prev. Then, in the
            // next loop, once prev is confirmed to be on a real line, we confirm it to split.
            splitIndex += prev;
            prev = words[i].length() + 1;
        }
        
        if(numOfLines > 0)
            throw new CrackingException("Line object does not need cracking!");
        
        // Create output strings.
        String[] output = new String[2];
        output[0] = input.content.substring(0, splitIndex);
        output[1] = input.content.substring(splitIndex);
        return output;
    }
    
    
    // Improved greedy word wrap
    // Return Goals:
    // ***int num of lines
    // ***
    // concept: greedyWordWrap returns an array of ints
    // each cell is the index of end of the last word
    // in the line.
    // Length of the array is the number of lines
    // Only annoying thing is that you'd have to always be subtract one
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    private static class CrackingException extends Exception
    {
        public CrackingException(String m) 
        {
            super(m);
        }
    }
}
