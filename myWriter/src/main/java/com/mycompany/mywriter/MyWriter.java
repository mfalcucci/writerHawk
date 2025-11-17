/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mywriter;

/**
 *
 * @author falcu
 */
public class MyWriter {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        
        new writingFrame().setVisible(true);
    }
}



/////// Minimum required functionality still needing adding ////////////

// Page seperations
// *** Page counts

// Saving function

// Export to PDF

// Italics, bolding, strikethroughs, etc

// Autocaps on slug/character lines
// *** Strange behavior with copy/paste

// Parenthesis on parentheticals
// *** Implemented correct behavior with ENTER key
// *** TAB key needs implementing; switching type does not add parenthesis
// *** Removing needs correcting; you shouldn't be able to delete a single parenthesis
// *** These can possibly be solved with a document filter

// Remove filter is not finished
// *** Case 4 doesn't work correctly when hitting delete on closing bracket. Deletes bracket, doesn't bring up the next element.

// Copy/paste has a strange behavior

// No undo/redo functionality.
