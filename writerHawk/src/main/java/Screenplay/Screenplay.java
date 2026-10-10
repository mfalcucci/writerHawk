package Screenplay;


import javax.swing.text.html.HTMLDocument;
import mfal.writerhawk.WriterHawk;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author falcu
 */
// Describes what's displayed on a jTextPane object, specifically in the case of
// the main writing frame. Deals with paging, formatting, resizing, etc.
public class Screenplay 
{
    public HTMLDocument document;
    public javax.swing.JTextPane textPane;
    
    public Screenplay(javax.swing.JTextPane textPane)
    {
        this.textPane = textPane;
        this.document = (HTMLDocument) textPane.getDocument();
        this.document.getStyleSheet().addRule(WriterHawk.readFileToString("displayStyleSheet.css"));
    }
}
