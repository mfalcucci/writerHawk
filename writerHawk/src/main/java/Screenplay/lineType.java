/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package Screenplay;

import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;

/**
 *
 * @author falcu
 */
// Describes types of line objects.
public enum lineType 
{
    SCENE,
    ACTION,
    CHAR,
    PAREN,
    DIALOGUE,
    TRANS,
    PAGESEP,
    ERROR;
    
    @Override
    public String toString()
    {
        return switch (this) {
            case SCENE -> "Scene";
            case ACTION -> "Action";
            case CHAR -> "Character";
            case PAREN -> "Parenthetical";
            case DIALOGUE -> "Dialogue";
            case TRANS -> "Transition";
            case PAGESEP -> "Page Break";
            case ERROR -> "ERROR";
        };
    }
    
    public static lineType toType(String input)
    {
        return switch (input) {
            case "Scene" -> SCENE;
            case "Action" -> ACTION;
            case "Character" -> CHAR;
            case "Parenthetical" -> PAREN;
            case "Dialogue" -> DIALOGUE;
            case "Transition" -> TRANS;
            case "Page Break" -> PAGESEP;
            case "hr" -> PAGESEP;
            case "p-implied" -> PAGESEP;
            default -> ERROR;
        };
    }
    
    // On input of a document and an offset within that document, return
    // the line type of the offset.
    public static lineType getType(HTMLDocument document, int offset)
    {
        // Ugly bit of a spaghetti code. Breaking it down:
        // From the document, get the element at the offset.
        // Get the attribute set of that element.
        // Get the CLASS attribute from that attr set, covert it to a string.
        // Finally, covert the string to a lineType. Return the lineType.
        lineType output = ERROR;
        try
        {
            output = toType(document.getParagraphElement(offset).getAttributes().getAttribute(HTML.Attribute.CLASS).toString());
        }
        catch(NullPointerException ex)
        {
            if(document.getParagraphElement(offset).getName().equals("p-implied") || document.getParagraphElement(offset).getName().equals("hr"))
            {
                output = PAGESEP;
            }
            else
                output = ERROR;
        }
        finally
        {
            return output;
        }
    }
}
