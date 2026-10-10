/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.mywriter;

/**
 *
 * @author falcu
 */
public enum scriptType 
{
    SCENE,
    ACTION,
    CHARACTER,
    PAREN,
    DIALOGUE,
    TRANS,
    PAGESEP;
    
    @Override
    public String toString()
    {
        return switch (this) {
            case SCENE -> "Scene";
            case ACTION -> "Action";
            case CHARACTER -> "Character";
            case PAREN -> "Parenthetical";
            case DIALOGUE -> "Dialogue";
            case TRANS -> "Transition";
            case PAGESEP -> "PageSep";
        };
    }
}
