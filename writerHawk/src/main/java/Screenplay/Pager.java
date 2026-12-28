/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Screenplay;

import static Screenplay.ScreenplayElement.getScreenplayElement;
import static Screenplay.ScreenplayElement.isPageBreak;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import static java.util.Arrays.copyOf;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import mfal.writerhawk.text2Html;


/**
 *
 * @author falcu
 */
// Handles the page count and page breaks of a screenplay object. 
public class Pager 
{
    protected Screenplay script;
    protected int pageCount = 1;
    protected int linesLeft;
    
    // 54 lines per page isn't a hard and fast rule irl. We assign a value only for computing. 
    private final int linesPerPage = 5;
    
    protected Pager(Screenplay script)
    {
        this.script = script;
        linesLeft = linesPerPage;
    }
    
    protected Pager(Screenplay script, int numOfLinesLeft)
    {
        this.script = script;
        linesLeft = numOfLinesLeft;
    }
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  MAIN METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    // Inserts page breaks into the script.
    public void paginate()
    {
        Element body = script.document.getDefaultRootElement().getElement(1);
        if(body.getElementCount() < 1)
        {
            // Nothing in the script!
            return;
        }
        
        int i = body.getElement(0).getStartOffset() + 1;
        while(i < script.document.getLength())
        {
            //Element e = this.document.getParagraphElement(i);
            try
            {
                ScreenplayElement e = getScreenplayElement(script, script.document.getParagraphElement(i));
                
                if(e instanceof Line line)
                    i = paginateElement(line);
                else if(e instanceof Div div)
                    i = paginateElement(div, false);
                else
                    i = e.getEnd();
            }
            catch (BadLocationException | IOException ex) 
            {
                System.getLogger(text2Html.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                i = script.document.getParagraphElement(i).getEndOffset();
            }
            catch (ScreenplayElement.ScreenplayElementException ex)
            {
                System.getLogger(text2Html.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                i++;
            }
            catch (NullPointerException ex)
            {
                // This probably means that the given offset is "in-between" elements and should be ignored.
                // Should probably change the constructors to throw a lineException and catch that instead, but
                // I need to check what else throws a line exception.
                i = script.document.getParagraphElement(i).getEndOffset();
            }
            
        }
    }
    
    
    // Removes page breaks from a script.
    public void depaginate()
    {
        // March through every element in the document, looking for pagebreaks.
        Element body = this.script.document.getDefaultRootElement().getElement(1);
        int i = 0;
        while(i < body.getElementCount() - 1)
        {
            Element e = body.getElement(i);
            if(!e.getName().equals("p-implied"))
            {
                // Only pageBreaks have an ID. If it has none, we can ignore it.
                i++;
                continue;
            }
            // pageBreak has been found. Remove it and join the adjacent ScreenplayElements.
            try
            {
                Element pageBreak = e.getElement(0);
                
                // Edge case: first element in script is a page break?
                if(i == 0)
                {
                    script.document.removeElement(pageBreak);
                    continue;
                }
                
                // Get the lines on either side of the page break.
                // Confirm they're not page breaks first.
                if(isPageBreak(body.getElement(i - 1)))
                {
                    // Left element is a page break. Remove it, and restart the loop.
                    script.document.removeElement(body.getElement(i - 1));
                    i--; // Decrement so that we restart on the same element.
                    continue;
                }
                else if(isPageBreak(body.getElement(i + 1)))
                {
                    // Right element is a page break. Remove it, and restart the loop.
                    script.document.removeElement(body.getElement(i + 1));
                    continue;
                }
                
                ScreenplayElement left = getScreenplayElement(script, body.getElement(i - 1));
                ScreenplayElement right = getScreenplayElement(script, body.getElement(i + 1));

                // Remove the page break.
                script.document.removeElement(pageBreak);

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
                    throw new ScreenplayElement.ScreenplayElementException("Error found in depagination: A line can't be cracked into a div!");
                }
            }
            catch (ScreenplayElement.ScreenplayElementException | BadLocationException | IOException ex)
            {
                System.getLogger(text2Html.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                i++;
            }
            
        }
    }
    
    
    // Analyzing a single line of the given script. Determines how many lines the line
    // uses, how many are left in the page, and if any page breaks are neccessary.
    // If a page break is needed, it will add one, cracking the line when possible.
    // Input is a line that could either be an action line, or a transition line.
    // Returns the offset of the next paragraph.
    protected int paginateElement(Line input) throws BadLocationException, IOException, Line.LineException
    {
        // Check if anything will fit on the page.
        if(linesLeft <= 0)
        {
            // Not able to crack. Put entire line on next page.
            pageCount++;
            linesLeft = linesPerPage;
            script.insertPageBreakBefore(input, pageCount);
        }

        // Something will fit on this page. But how much?
        // Calculate how many lines this line will use.
        int inputLineCount[] = greedyWordWrap(input);
        
        // Determine if the current page can fit the input
        if(linesLeft - inputLineCount.length + input.getPadding() >= 0)
        {
            // *** If it can, update the running total and return the end offset
            linesLeft -= inputLineCount.length + input.getPadding();
            return input.getEnd();
        }
        
        // If there's not enough space, a new page is needed. 
        // We know there's space for something. Crack the input.
        String[] contents;
        try 
        {
            contents = crackLineContent(input, inputLineCount[linesLeft - 1]);
        } 
        catch (CrackingException ex) 
        {
            System.getLogger(Pager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            linesLeft -= inputLineCount.length + input.getPadding();
            return input.getEnd();
        }
        
        // Update the contents of the target line to the first half of the crack.
        script.updateLine(input, contents[0], input.cracked);
        
        // Create the new page with the second half of the crack.
        pageCount++;
        linesLeft = linesPerPage;
        Line newContent = Line.createEmptyLine(script, input.type, contents[1], true);
        return script.insertPageBreakAfter(input, newContent, pageCount);
    }
    
    
    // Analyzes a Div within a script. Determines if the input Div can fit on
    // the current page. If it can, it updates the running total. If not,
    // it determines which specific line in the div goes over, and throws
    // to the paginate helper method of that type of line to determine
    // how it should be handled. 
    //Returns the start of the next element, which may be the right half of the cracked div.
    protected int paginateElement(Div input, boolean force) throws BadLocationException, IOException, ScreenplayElement.ScreenplayElementException
    {
        // Check if anything will fit on the page.
        if(linesLeft <= 0)
        {
            // Not able to crack. Put entire line on next page.
            pageCount++;
            resetLinesLeft();
            script.insertPageBreakBefore(input, pageCount);
        }

        // Something will fit on this page. But how much?
        // Calculate how many lines the entire div will use.
        int inputLineLengths[][] = greedyWordWrap(input);
        
        // March through inputLineLengths, subtracting the lengths from linesLeft
        // We want to find the line that goes over the limit, if any do.
        int targetIndex = 0;
        boolean endOfPage = false;
        int lineCount;
        while(targetIndex < inputLineLengths.length)
        {
            lineCount = inputLineLengths[targetIndex].length + input.lines[targetIndex].getPadding();
            if(linesLeft - lineCount >= 0)
            {
                // There is enough space, onto the next line.
                linesLeft -= lineCount; // Remove the div padding so we can use it again next loop.
                targetIndex++;
            }
            else
            {
                // There is not enough space.
                endOfPage = true;
                break;
            }
        }
        
        if(endOfPage == false)
        {
            linesLeft -= input.getPadding(); // Add the div padding.
            return input.getEnd();
        }
        
        // Page break is needed. We may also need to crack the div as well.
        try
        {
            if(force == false)
            {
                // Let the target line deal with the pagination and its edge cases.
                int output = input.lines[targetIndex].paginateHelper(this, input, inputLineLengths, targetIndex);
                return output;
            }
            else
            {
                // Screw the edge cases, just cut the div in two.
                // Crack the target line.
                String[] contents = crackLineContent(input.lines[targetIndex], inputLineLengths[targetIndex][linesLeft - 1]);

                // Crack the div.
                Div Rdiv = input.crackDiv(targetIndex, true);

                // Update Ldiv with the new content.
                input.lines[input.lines.length - 1].content = contents[0];
                script.updateDiv(input, input.lines);

                // Update Rdiv with the new content.
                if(Rdiv.lines[0].type == lineType.CHAR)
                {
                    Rdiv.lines[1].content = contents[1];
                    Rdiv.lines[1].cracked = true;
                }
                else
                {
                    Rdiv.lines[0].content = contents[1];
                    Rdiv.lines[0].cracked = true;
                }

                // Insert page break and Rdiv.
                pageCount++;
                resetLinesLeft();
                return script.insertPageBreakAfter(input, Rdiv, pageCount);
            }
        }
        catch(CrackingException ex)
        {
            System.getLogger(Screenplay.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return input.getEnd();
        }
        
    }
    
    
    
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  INTERNAL METHODS  /////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    
    // Calculates the number of lines a type of Line object will take using greedyWordWrapping.
    // Returns an array of ints, where each int is the index of the end of each line on
    // the content field of the input Line.
    // The length of the array will by the number of lines it needs.
    private int[] greedyWordWrap(Line input)
    {
        // Split paragraph into words.
        String[] words = input.content.split("[ -]");
        
        // Get the total number of lines the paragraph consists of.
        // Calculate word wrapping manually by marching through each word.
        int spaceLeft = input.getCharLength();
        int contentIndex = 0;
        ArrayList<Integer> totalLines = new ArrayList<Integer>();
        for(int j = 0; j < words.length; j++)
        {
            // If the word is bigger than the amount of space left:
            if(1 + words[j].length() > spaceLeft)
            {
                // Needs a new line, put the current word on that line.
                spaceLeft = input.getCharLength() - words[j].length();
                totalLines.add(contentIndex);
            }
            else
            {
                spaceLeft -= 1+ words[j].length();
            }
            contentIndex = contentIndex + 1 + words[j].length();
        }
        
        totalLines.add(contentIndex); // Add the final line.
        return totalLines.stream().mapToInt(i->i).toArray();
        
    }
    
    // Calculates the number of lines each Line object in a Div will take using greedyWordWrapping.
    // Returns an array of int arrays, where each array represents a Line object, and
    // each cell in the inner arrays represents the index of the Line's content where 
    // each line ends. The size of the inner array is the number of lines the Line
    // object will take.
    private int[][] greedyWordWrap(Div input)
    {
        int[][] output = new int[input.lines.length][];
        for(int i = 0; i < output.length; i++)
        {
            output[i] = greedyWordWrap(input.lines[i]);
        }
        
        return output;
    }
    
    protected void resetLinesLeft()
    {
        linesLeft = linesPerPage;
    }
    
    
    // Crack the content of a line in two, depending on how many lines are needed.
    // Input is the target Line object, and the index to split its contents.
    // Split is inclusive to the right side.
    // Returns an array of Strings. The first value is the first half of the line's content,
    // the second half is the remainder.
    protected String[] crackLineContent(Line input, int splitIndex) throws CrackingException
    {
        if(splitIndex == 0 || splitIndex > input.content.length())
            throw new CrackingException("Line object does not need cracking!");
        
        // Create output strings.
        String[] output = new String[2];
        output[0] = input.content.substring(0, splitIndex);
        output[1] = input.content.substring(splitIndex);
        return output;
    }
    
    
    
    // Combines two adjacent lines in the script, removing the right line.
    private void lineXline(Line left, Line right) throws ScreenplayElement.ScreenplayElementException, BadLocationException, IOException
    {
        // Check that the two lines match types.
        if(left.type != right.type)
            // Can't happen. Throw an error, but it may get ignored.
            throw new ScreenplayElement.ScreenplayElementException("Line X Line type mismatch on depagination!");
        
        // Append the right line's contents to the left line.
        String newContent = left.content + " " + right.content;
        script.updateLine(left, newContent, false);
        
        // Delete the right line.
        script.document.removeElement(right.e);
    }
    
    // Combines an adjacent div and line, removing the line.
    private void divXline(Div left, Line right) throws ScreenplayElement.ScreenplayElementException, BadLocationException, IOException
    {
        int i = left.lines.length - 1;

        // Confirm that the cracked element in div matches the right line.
        if(left.lines[i].type != right.type)
            // Can't happen. Throw an error, but it may get ignored.
            throw new ScreenplayElement.ScreenplayElementException("Div X Line type mismatch on depagination!");
        
        // Append the right line's content to the cracked line in the left div.
        String newContent = left.lines[i].content + " " + right.content;
        left.lines[i].content = newContent;
        script.updateDiv(left, left.lines);
        
        // Delete the right line.
        script.document.removeElement(right.e);
    }
    
    // Combines two adjacent divs, removing the right div.
    private void divXdiv(Div left, Div right) throws ScreenplayElement.ScreenplayElementException, BadLocationException, IOException
    {
        int leftIndex = left.lines.length - 1; // By necessity, the last line in the div must be the cracked one.
        int rightIndex = right.getCrackedLineIndex();
        int offset = 0;
        
        // Confirm that the cracked element in div matches the right line.
        if(left.lines[leftIndex].type == right.lines[rightIndex].type)
        {
            // In this case, the leftIndex and rightIndex need to be combined.
            // Append the right line's content to the cracked line in the left div.
            String newContent = left.lines[leftIndex].content + " " + right.lines[rightIndex].content;
            left.lines[leftIndex].content = newContent;
            offset = 1;
        }
        
        // Combine the lines array in the left and right div, starting from but not including the cracked line in the right div.
        Line[] newDivLines = new Line[left.lines.length + right.lines.length - rightIndex - offset];
        System.arraycopy(left.lines, 0, newDivLines, 0, left.lines.length);
        if(rightIndex + offset < right.lines.length) // Ensures that the right cracked line was not the last dialogue line in the div.
            System.arraycopy(right.lines, rightIndex + offset, newDivLines, left.lines.length + 1, right.lines.length - rightIndex - offset);
        
        // Update the left div, and delete the right div.
        script.updateDiv(left, newDivLines);
        script.document.removeElement(right.e);
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////  HELPER METHODS  ///////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    
    public void resetPager()
    {
        pageCount = 1;
        linesLeft = linesPerPage;
    }
    
    
    ///////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////  EXCEPTIONS  /////////////////////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////////////
    public static class CrackingException extends Exception
    {
        public CrackingException(String m) 
        {
            super(m);
        }
    }
}







//    public int paginate(Div input) throws BadLocationException, IOException, Line.LineException, Div.DivException
//    {
//        // Check if anything will fit on the page.
//        if(linesLeft == 0)
//        {
//            // Not able to crack. Put entire line on next page.
//            pageCount++;
//            linesLeft = linesPerPage;
//            return script.insertPageBreakBefore(input, pageCount);
//        }
//
//        // Something will fit on this page. But how much?
//        // Calculate how many lines the entire div will use.
//        int inputLineLengths[][] = greedyWordWrap(input);
//        
//        // March through inputLineLengths, subtracting the lengths from linesLeft
//        // We want to find the line that goes over the limit, if any do.
//        int targetIndex = 0;
//        boolean endOfPage = false;
//        int lineCount = 0;
//        while(targetIndex < inputLineLengths.length)
//        {
//            lineCount = inputLineLengths[targetIndex].length + input.lines[targetIndex].getPadding() + Div.padding;
//            if(linesLeft - lineCount >= 0)
//            {
//                // There is enough space, onto the next line.
//                linesLeft -= lineCount - Div.padding; // Remove the div padding so we can use it again next loop.
//                targetIndex++;
//            }
//            else
//            {
//                // There is not enough space.
//                endOfPage = true;
//                break;
//            }
//        }
//        
//        if(endOfPage == false)
//            return input.end;
//        
//        // Page break is needed.
//        // Do we need to crack a line, the div, or nothing?
//        if(linesLeft - lineCount == -1)
//        {
//            // The div padding is what brings it over.
//            // Do we need to crack the div?
//            if(targetIndex == inputLineLengths.length)
//            {
//                // Entire div just barely fits
//                linesLeft = 0; // Let the next loop deal with this.
//                return input.end;
//            }
//            else
//            {
//                // The current line will fit, but not the entire div.
//                // We must split the div.
//                // Cases:
//                // curr is SCENE
//                // *** Pagebreak before all
//                // curr is ACTION
//                // *** Impossible, default
//                // curr is CHARACTER
//                // *** Pagebreak before all
//                // curr is PAREN
//                // *** 
//                // curr is DIALOGUE
//                // *** Pagebreak be
//            }
//        }
//        
//        // targetIndex is the line that goes too far.
//        // linesLeft is how much we need to truncate it.
//        int splitIndex = inputLineLengths[targetIndex][linesLeft - 1];
//        int output;
//        pageCount++;
//        try
//        {
//            switch (input.lines[targetIndex].type)
//            {
//                case DIALOGUE:
//                {
//                    // Crack the target dialogue in two
//                    // We must add back in the target line length to linesLeft, since it got subtracted earlier.
//                    String[] contents = crackLineContent(input.lines[targetIndex], splitIndex);
//                    
//                    // We must create two new divs: leftDiv, and rightDiv.
//                    // Start with getting the rightDiv's lines.
//                    Line[] rightDivLines;
//                    int i = 0;
//                    
//                    // Determine if the starting character line needs porting over.
//                    if(input.lines[0].type == lineType.CHAR)
//                    {
//                        rightDivLines = new Line[input.lines.length - targetIndex + 1];
//                        rightDivLines[0] = input.lines[0];
//                        i++;
//                    }
//                    else
//                    {
//                        rightDivLines = new Line[input.lines.length - targetIndex];
//                    }
//                    
//                    // Add the right half of the cracked dialogue line to the right div.
//                    rightDivLines[i] = Line.createEmptyLine(script, lineType.DIALOGUE, contents[1]);
//                    i++;
//                    // Copy the remainder of the input lines into rightDivLines.
//                    System.arraycopy(input.lines, targetIndex + 1, rightDivLines, i, rightDivLines.length - i);
//                    
//                    // Update the input div to end at the target input with new content
//                    Line[] leftDivLines = copyOf(input.lines, targetIndex + 1);
//                    leftDivLines[targetIndex] = Line.createEmptyLine(script, lineType.DIALOGUE, contents[0]);
//                    input = script.updateDiv(input, leftDivLines);
//                    
//                    // Actually create an empty Div object for the right div.
//                    Div newDiv = Div.createEmptyDiv(script, rightDivLines);
//                    
//                    // Insert page break and new empty div.
//                    output = script.insertPageBreakAfter(input, newDiv, pageCount);
//                    break;
//                }
//                case ACTION:
//                {
//                    // Crack the action line in two.
//                    // We must add back in the target line length to linesLeft, since it got subtracted earlier.
//                    String[] contents = crackLineContent(input.lines[targetIndex], splitIndex);
//                    
//                    // Update the target line.
//                    script.updateLine(input.lines[targetIndex], contents[0]);
//                    
//                    // Add a page break and new line after the input div.
//                    Line newContent = Line.createEmptyLine(script, input.lines[targetIndex].type, contents[1]);
//                    output = script.insertPageBreakAfter(input, newContent, pageCount);
//                    break;
//                }
//                default:
//                {
//                    output = script.insertPageBreakBefore(input, pageCount);
//                }
//            }
//        }
//        catch (CrackingException ex)
//        {
//            // Div didn't need cracking in the end.
//            System.getLogger(Pager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
//            while(targetIndex < inputLineLengths.length) // I suspect this may be wrong.
//            {
//                linesLeft -= inputLineLengths[targetIndex].length;
//                targetIndex++;
//            }
//            
//            return input.end;
//        }
//        
//        linesLeft = linesPerPage;
//        return output;
//    }
