/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package Screenplay;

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
            case PAGESEP -> "PageSep";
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
            case "PageSep" -> PAGESEP;
            default -> ERROR;
        };
    }
}
