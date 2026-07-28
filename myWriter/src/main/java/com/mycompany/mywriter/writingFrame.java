package com.mycompany.mywriter;
import com.itextpdf.html2pdf.HtmlConverter;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.io.*;
import java.text.AttributedCharacterIterator;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JViewport;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.Element;
import javax.swing.text.Position;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author falcu
 */
public class writingFrame extends javax.swing.JFrame {
    
    // Sinful global variables. Used to pass values into listeners that normally can't take them.
    // Primitive thread-sync semaphore. Used to prevent type changes during caret updates.
    Boolean typeSelectFlag = false;
    // Used to tell the typeSelect listener what the previous type was.
    // Note: this variable should ONLY be read by the typeSelect listener. Otherwise, it may hold an incorrect value.
    String prevType = "";
    
    // Lines per page isn't a hard and fast rule irl. We assign a value only for computing.
    private final int linesPerPage = 54;
    
    
    /**
     * Creates new form writingFrame
     */
    public writingFrame() {
        initComponents();
        
        //BigBertha Test File
        String script = readHTMLtoString("D:/NerdShit/screenwritingSoftware/myWriter/src/main/java/com/mycompany/mywriter/realTestFile.html");

        //SonOfClunker Test File
        //String script = readHTMLtoString("C:/Users/thesu/OneDrive/Desktop/NerdShit/screenwritingSoftware/myWriter/src/main/java/com/mycompany/mywriter/realTestFile.html");
        
        // I really should add a proper file select system...
        
        // Jank system to add correct style to ducment; will improve later.
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        document.setDocumentFilter(new scriptFilter());
        textPane.setDocument(document);
        resizeTextArea();
        textPane.setText(script);
        
        typeSelectFlag = true;
        typeSelect.setSelectedValue("Scene", true);
        typeSelectFlag = false;
        
        try 
        {
            maintainScriptInvariables(null);
        } 
        catch (BadLocationException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        try 
        {
            exportToPDF();
        } catch (FileNotFoundException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        pageNumLabel.setText("Page 1");
        
        
    }
    
    private String readHTMLtoString(String filename)
    {
        StringBuilder html = new StringBuilder();
        try(BufferedReader in = new BufferedReader(new FileReader(filename));)
        {
            String str;
            while ((str = in.readLine()) != null) 
            {
                html.append(str);
            }
            in.close();
        } 
        catch (IOException e) 
        {
            System.out.println("File failed to open, something fucked up.");
        }
        
        return html.toString();
    }

    
    
    
    
    public class scriptFilter extends DocumentFilter
    {
        @Override
        public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException
        {
            System.out.println("Inserting");

            // Get type of paragraph being inserted into.
            String type = Paragraph.getParagraphType(textPane, offset);
            
            // If the paragraph demands caps, capitalize the inserting string.
            if("Scene".equals(type) || "Character".equals(type) || "Transition".equals(type))
            {
                super.insertString(fb, offset, string.toUpperCase(), attr);
            }
            else
                super.insertString(fb, offset, string, attr);
            
            try 
            {
                maintainScriptInvariables(fb);
            } 
            catch (IOException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        @Override
        public void remove(DocumentFilter.FilterBypass fb, int offset, int len) throws BadLocationException
        {
            System.out.println("Removing " + offset + " " + len);
            Paragraph para = new Paragraph(textPane, offset);
            
            // If we are in a parenthetical, we cannot remove the parenthesis.
            // We assume that the element starts and ends with parenthesis.
            if("Parenthetical".equals(para.type))
            {
                HTMLDocument document = (HTMLDocument) textPane.getDocument();
                
                // Cases to consider
                // Case 1: the entire parenthetical is selected.
                if(para.start == offset && offset + len == para.end)
                {
                    // Remove the entire element.
                    document.removeElement(para.e);
                    return;
                }
                // Case 2: the parenthesis are empty.
                else if(para.end - para.start == 2)
                {
                    // Remove the entire element.
                    document.removeElement(para.e);
                    return;
                }
                // Case 3: the opening parenthesis is selected.
                else if(para.start == offset && len > 0)
                {
                    // Remove everything but the opening parenthesis.
                    super.remove(fb, offset + 1, len - 1);
                    return;
                }
                // Case 4: the closing parenthesis is selected.
                else if(offset + len >= para.end && len > 0)
                {
                    // Perform the removal. This will delete the closing parenthesis.
                    super.remove(fb, offset, len);
                    
                    // Add the parenthesis back in.
                    // Not sure how updating works, so just to be safe:
                    para = new Paragraph(document, para.start);
                    super.replace(fb, para.end, 0, ")", null);
                    return;
                }
            }
            
            super.remove(fb, offset, len);
            
            try 
            {
                maintainScriptInvariables(fb);
            } 
            catch (IOException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        @Override
        public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException
        {
            System.out.println("Replacing");
            // Get type of paragraph being inserted into.
            String type = Paragraph.getParagraphType(textPane, offset);
            
            // If the paragraph demands caps, capitalize the inserting string.
            if("Scene".equals(type) || "Character".equals(type) || "Transition".equals(type))
            {
                super.replace(fb, offset, length, text.toUpperCase(), attrs);
            }
            else
                super.replace(fb, offset, length, text, attrs);
            
            try 
            {
                maintainScriptInvariables(fb);
            } 
            catch (IOException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        toolPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        typeSelect = new javax.swing.JList<>();
        fontSpinner = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(16, 0, 1000, 2));
        debug = new javax.swing.JButton();
        textPaneScrollPane = new javax.swing.JScrollPane();
        textPane = new javax.swing.JTextPane();
        pageNumLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        typeSelect.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Scene", "Action", "Character", "Parenthetical", "Dialogue", "Transition", " " };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        typeSelect.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                typeSelectValueChanged(evt);
            }
        });
        jScrollPane1.setViewportView(typeSelect);

        fontSpinner.setValue(12);
        fontSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                fontSpinnerStateChanged(evt);
            }
        });

        debug.setText("debug!");
        debug.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                debugActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout toolPanelLayout = new javax.swing.GroupLayout(toolPanel);
        toolPanel.setLayout(toolPanelLayout);
        toolPanelLayout.setHorizontalGroup(
            toolPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, toolPanelLayout.createSequentialGroup()
                .addContainerGap(56, Short.MAX_VALUE)
                .addGroup(toolPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(debug)
                    .addGroup(toolPanelLayout.createSequentialGroup()
                        .addComponent(fontSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(21, 21, 21))
        );
        toolPanelLayout.setVerticalGroup(
            toolPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(toolPanelLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(toolPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 287, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fontSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(debug)
                .addContainerGap(83, Short.MAX_VALUE))
        );

        textPane.setContentType("text/html"); // NOI18N
        textPane.addCaretListener(new javax.swing.event.CaretListener() {
            public void caretUpdate(javax.swing.event.CaretEvent evt) {
                textPaneCaretUpdate(evt);
            }
        });
        textPane.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentMoved(java.awt.event.ComponentEvent evt) {
                onScroll(evt);
            }
        });
        textPane.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                textPaneKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                textPaneKeyTyped(evt);
            }
        });
        textPaneScrollPane.setViewportView(textPane);

        pageNumLabel.setText("jLabel1");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(textPaneScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 715, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(pageNumLabel)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(toolPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(toolPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pageNumLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(textPaneScrollPane)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void fontSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_fontSpinnerStateChanged
        resizeTextArea();
    }//GEN-LAST:event_fontSpinnerStateChanged

    // When the caret is moved, update the typeSelecter to reflect the type of text selected.
    private void textPaneCaretUpdate(javax.swing.event.CaretEvent evt) {//GEN-FIRST:event_textPaneCaretUpdate
        String target = Paragraph.getParagraphType(textPane, textPane.getCaretPosition());
        
        if(target == null)
        {
            // This can sometimes occur if there's no paragraph elements in the body text.
            // Fix this by inserting a paragraph element manually.
            typeSelectFlag = true;
            typeSelect.setSelectedValue("Scene", true);
            typeSelectFlag = false;
            
            String script = textPane.getText();
            script = script.replace("<body></body>", "<body><p class=\"Scene\"></p></body>");
            textPane.setText(script);
            
            return;
        }
        
//        if(target.equals("PageNumber"))
//        {
//            // Under no circumstance do we want to have a page number selected.
//            // See if we are on the right side of the page number paragraph.
//            if(Paragraph.getParagraphType(textPane, textPane.getCaretPosition()+1).equals("PageNumber"))
//            {
//                
//            }
//        }
        
        // Save previous type for later.
        String oldType = typeSelect.getSelectedValue();
        
        // Change typeSelect list without triggering the listener.
        // This is achieved by locking the list, and letting the listener try and fail to unlock it.
        typeSelectFlag = true;
        typeSelect.setSelectedValue(target, true);
        typeSelectFlag = false;
        
        // Parentheticals have a unique behavior with caret updates. We never want to be outside the parenthesis.
        // We assume that a parenthetical will always have at least 2 characters: the parenthesis.
        if("Parenthetical".equals(target))
        {
            int offset = textPane.getCaretPosition();
            Paragraph para;
            try 
            {
                para = new Paragraph(textPane, offset);
            } 
            catch (BadLocationException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return;
            }
            
            // Case 1: Entering the parenthetical from the left.
            if(offset == para.start && !"Parenthetical".equals(oldType))
                textPane.setCaretPosition(offset + 1);
            // Case 2: Exiting the parenthetical from the left.
            else if(offset == para.start && "Parenthetical".equals(oldType))
            {
                // Edge case: if we're entering from another parenthetical element, it looks identical to an exit. In this case, do nothing.
                if("Parenthetical".equals(Paragraph.getParagraphType(textPane, offset - 1)))
                    return;
                
                textPane.setCaretPosition(offset - 1);
            }
            // Case 3: Entering the parenthetical from right.
            else if(offset == para.end && !"Parenthetical".equals(oldType))
                textPane.setCaretPosition(offset - 1);
            // Case 4: Exiting the parenthetical from right.
            else if(offset == para.end && "Parenthetical".equals(oldType))
            {
                // Edge case: if we're entering from another parenthetical element, it looks identical to an exit. In this case, do nothing.
                if("Parenthetical".equals(Paragraph.getParagraphType(textPane, offset + 2)))
                    return;
                
                textPane.setCaretPosition(offset + 1);
            }
        }
    }//GEN-LAST:event_textPaneCaretUpdate

    // When the type is changed, change the current element to whatever type (class) is selected.
    // Note: going into this listener, we assume that prevType holds the previous selected type.
    // Coming out of this listener, prevType will hold the current type.
    private void typeSelectValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_typeSelectValueChanged
        if(typeSelectFlag == true)
        {
            // Caret is updating. Don't change anything.
            return;
        }
        
        String type = typeSelect.getSelectedValue();
        int offset = textPane.getCaretPosition();
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        Element e = document.getParagraphElement(offset);
        
        // Get content of the element.
        int length = e.getEndOffset() - e.getStartOffset() - 1;
        String content;
        try 
        {
            content = document.getText(e.getStartOffset(), length);
        } 
        catch (BadLocationException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }
        
        System.out.println("Firing! " + type + " " + prevType);
        
        
        // If we're switching out of a parenthetical, make sure to remove the parenthesis by trimming the edges.
        if("Parenthetical".equals(prevType))
        {
            
            content = content.substring(1, content.length() - 2);
        }
        
        // If we're switching to a parenthetical, make sure there are parenthesis.
        if("Parenthetical".equals(type) && !content.matches("(.*)"))
        {
            content = "(" + content + ")";
        }
        
        // Replace the element.
        try 
        {
            document.setOuterHTML(e, "<p class=" + type + ">" + content + "</p>");
        } 
        catch (BadLocationException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
        } 
        catch (IOException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        textPane.setCaretPosition(offset);
        prevType = type;
    }//GEN-LAST:event_typeSelectValueChanged

    private void textPaneKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_textPaneKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_textPaneKeyTyped

    private void textPaneKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_textPaneKeyPressed
        if(!textPane.isFocusOwner())
            return;
        
        switch (evt.getKeyCode())
        {
            case KeyEvent.VK_TAB:
            {
                switchType(true);
                evt.consume();
                break;
            }
            
            case KeyEvent.VK_ENTER:
            {
                evt.consume();
                insertNewElement();
                break;
            }
        }
    }//GEN-LAST:event_textPaneKeyPressed

    private void debugActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_debugActionPerformed
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        System.out.println("Debug!");
        System.out.println(textPane.getText());
//        try {
//            maintainScriptInvariables(null);
//        } catch (BadLocationException ex) {
//            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }//GEN-LAST:event_debugActionPerformed

    private void onScroll(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_onScroll
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        JViewport viewport = textPaneScrollPane.getViewport();
        Point startPoint = viewport.getViewPosition();
        int offset = textPane.viewToModel(startPoint);
        
        // Find the greatest pageBreak offset without going over offset.
        int page = 2;
        Element pageBreak = document.getElement(String.valueOf(page));
        while(pageBreak != null)
        {
            if(pageBreak.getStartOffset() < offset)
            {
                page++;
                pageBreak = document.getElement(String.valueOf(page));
            }
            else
            {
                // The current page is past the offset. Go back one.
                page--;
                break;
            }
        }
        
        // If we're on the last page, page will be one too high. Correct this.
        if(pageBreak == null)
            page--;
        
        pageNumLabel.setText("Page " + page);
    }//GEN-LAST:event_onScroll

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(writingFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(writingFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(writingFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(writingFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new writingFrame().setVisible(true);
            }
        });
    }
    
    // Resize the HTML text so that it reflects the new font size.
    // This means changing both the font size and the margins.
    private void resizeTextArea()
    {
        int fontSize = (int) fontSpinner.getValue();
        int fontWidth = (int) Math.round(fontSize * 0.6); // 0.6 value derived via black magic.
        
        // Set the margins for action lines.
        // Action lines run the full length of the margins.
        String action = ".Action { width: " + fontWidth * Paragraph.actionWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.actionMargin + "pt;\n"
                + "margin-left: 0pt;\n"
                + "text-align:left;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        // Set the margins for the dialogue lines.
        // Dialogue is 1 inch from the left margin and 2.5 inches from the left margin
        String dialogue = ".Dialogue { width: " + fontWidth * Paragraph.dialogueWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.dialogueMargin + "pt;\n"
                + "margin-top: 0pt;\n"
                + "text-align:left;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        // Set the margins for the scene lines.
        String scene = ".Scene { width: " + fontWidth * Paragraph.sceneWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.sceneMargin + "pt;\n"
                + "text-align:left;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        // Set the margins for the character lines.
        String character = ".Character { width: " + fontWidth * Paragraph.characterWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.characterMargin + "pt;\n"
                + "margin-bottom: 0pt;\n"
                + "text-align:left;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        // Set the margins for the parenthesis lines.
        String paren = ".Parenthetical { width: " + fontWidth * Paragraph.parenWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.parenMargin + "pt;\n"
                + "margin-bottom: 0pt;\n"
                + "margin-top: 0pt;\n"
                + "text-align:left;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        // Set the margins for the transition lines.
        String trans = ".Transition { width: " + fontWidth * Paragraph.transitionWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.transitionMarginLeft + "pt;\n"
                + "text-align:right;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        // Set the margins for the page numbers.
        String pageNum = ".PageNumber { width: " + fontWidth * Paragraph.pageNumberWidth + "pt;\n"
                + "font-size: " + fontSize + "pt;\n"
                + "margin-left: " + fontWidth * Paragraph.pageNumberMarginLeft + "pt;\n"
                + "text-align:right;\n"
                + "font-family:'Courier New';\n"
                + "word-wrap: break-word; }\n";
        
        String css =  action + dialogue + scene + character + paren + trans + pageNum;
        
        // Update css sheet with new styles.
        try (FileWriter cssFile = new FileWriter("displayStyleSheet.css")) 
        {
                cssFile.write(css);
        }
        catch (IOException ex)
        {
            System.out.println("Saving CSS settings failed!");
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
        }

        // Add new styles to document.
        // textPane document needs to be HTMLDocument, hence wonky casting.
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        document.getStyleSheet().addRule(css);
    }
    
    // Resize the HTML text so that it reflects the new font size.
    // This means changing both the font size and the margins.
    private void resizeTextArea_LEGACY()
    {
        System.out.println(textPane.getText());
        
        int fontSize = (int) fontSpinner.getValue();
        int fontWidth = (int) Math.round(fontSize * 0.6); // 0.6 value derived via black magic.
        String regex;
        String replace;
        int width;
        int left;

        // Split the script into its head and body. This will prevent changes from being made to the body.
        String script[] = textPane.getText().split("</head>");

        // Set the margins for action lines.
        // Action lines run the full length of the margins.
        width = fontWidth * Paragraph.actionWidth;
        left = fontWidth * Paragraph.actionMargin;
        
        regex = "Action \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "Action { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        // Set the margins for the dialogue lines.
        // Dialogue is 1 inch from the left margin and 2.5 inches from the left margin
        width = fontWidth * Paragraph.dialogueWidth;
        left = fontWidth * Paragraph.dialogueMargin;
        
        regex = "Dialogue \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "Dialogue { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        // Set the margins for the scene lines.
        width = fontWidth * Paragraph.sceneWidth;
        left = fontWidth * Paragraph.sceneMargin;
        
        regex = "Scene \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "Scene { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        // Set the margins for the character lines.
        width = fontWidth * Paragraph.characterWidth;
        left = fontWidth * Paragraph.characterMargin;
        
        regex = "Character \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "Character { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        // Set the margins for the parenthesis lines.
        width = fontWidth * Paragraph.parenWidth;
        left = fontWidth * Paragraph.parenMargin;
        
        regex = "Parenthetical \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "Parenthetical { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        // Set the margins for the parenthesis lines.
        width = fontWidth * Paragraph.transitionWidth;
        left = fontWidth * Paragraph.transitionMarginLeft;
        
        regex = "Transition \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "Transition { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        // Set the margins for the page numbers.
        width = fontWidth * Paragraph.pageNumberWidth;
        left = fontWidth * Paragraph.pageNumberMarginLeft;
        
        regex = "PageNumber \\{ width: \\d+pt; font-size: \\d+pt; margin-left: \\d+pt;";
        replace = "PageNumber { width: " + width + "pt; font-size: " + fontSize + "pt; margin-left: " + left + "pt;";
        script[0] = script[0].replaceAll(regex, replace);
        
        
        // Reattach head before returning.
        textPane.setText(script[0] + "</head>" + script[1]);
    }
    
    // Cycle the type being selected based on what is currently selected.
    // tab is true if this method was triggered by a tab hit, false if by an enter hit.
    private String switchType(boolean tab)
    {
        String curr = typeSelect.getSelectedValue();
        
        switch (curr)
        {
            // Scene should go to action, no matter what.
            case "Scene":
                typeSelect.setSelectedValue("Action", true);
                break;
            
            // On a tab, action should go to character. On an enter, it stays as action.
            case "Action":
                if(tab)
                    typeSelect.setSelectedValue("Character", true);
                
                break;
            
            // On a tab, character goes to a transition. On an enter, it goes to dialogue.
            case "Character":
                if(tab)
                    typeSelect.setSelectedValue("Transition", true);
                else
                    typeSelect.setSelectedValue("Dialogue", true);
                
                break;
                
            // Parenthetical always goes to dialogue.
            case "Parenthetical":
                typeSelect.setSelectedValue("Dialogue", true);
                break;
            
            // On a tab, dialogue goes to a parenthetical. On an enter, it goes to action.
            case "Dialogue":
                if(tab)
                    typeSelect.setSelectedValue("Parenthetical", true);
                else
                    typeSelect.setSelectedValue("Action", true);
                
                break;
            
            // Transition always goes to scene.
            case "Transition":
                typeSelect.setSelectedValue("Scene", true);
                break;
            
            default:
                return null;
            
        }
        
        return typeSelect.getSelectedValue();
    }
    
    // Insert a new paragraph into the script. Triggers when ENTER is pressed.
    private void insertNewElement()
    {
        String content;
        int offset = textPane.getCaretPosition();
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        Element e = document.getParagraphElement(offset);
        String type = e.getAttributes().getAttribute(HTML.Attribute.CLASS).toString();
        int start = e.getStartOffset();
        int end = e.getEndOffset();
        
        // Get content for new element, and remove said content from the current one.
        if("Parenthetical".equals(type))
        {
            // Use special helper to get correct content out of a parenthetical.
            content = insertNewElementParenHelper(document, e, offset, start, end);
        }
        else
        {
            // Get content from element, starting at the caret position and going to the end of the paragraph.
            try 
            {
                content = document.getText(offset, end - offset);
            } 
            catch (BadLocationException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return;
            }

            // Remove content from the current element by replacing the element wholesale.
            try {
                document.setOuterHTML(e, "<p class=" + typeSelect.getSelectedValue() + ">" + document.getText(start, offset - start) + "</p>"); 
            } 
            catch (BadLocationException | IOException ex)
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return;
            }
        }
        
        // Switch the type selected without triggering the typeSelectListener.
        textPane.setCaretPosition(start);
        typeSelectFlag = true;
        type = switchType(false);
        typeSelectFlag = false;
        
        // If the new type is a parenthetical, we need to add parenthesis.
        if("Parenthetical".equals(type))
        {
            content = "(" + content + ")";
        }
        
        // Insert new element after the current element, with the new content and right type.
        try 
        {
            document.insertAfterEnd(e, "<p class=" + type + ">" + content + "</p>");
        } 
        catch (BadLocationException | IOException ex) 
        {
            Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }
        
        // Put the caret at the start of the new element.
        // This will trigger typeSelectListener.
        textPane.setCaretPosition(offset + 1);
    }
//    
//    // Parentheticals have weird edge cases with grabbing their content, this method deals with them.
//    // Returns all the content, excluding the parenthesis, to the right of the offset, and removes said content from the parenthetical.
//    private String insertNewElementParenHelper(HTMLDocument document, Element e, int offset, int start, int end)
//    {
//        String content = "";
//        end = end - 1; // Small corrective factor, this places 'end' right after the last parenthesis.
//        // If we're right at the start of the element, we 
//        // Put the caret at the start of the new element.
//        // This will trigger typeSelectListener.
//        textPane.setCaretPosition(offset + 1);
//    }
    
    // Parentheticals have weird edge cases with grabbing their content, this method deals with them.
    // Returns all the content, excluding the parenthesis, to the right of the offset, and removes said content from the parenthetical.
    private String insertNewElementParenHelper(HTMLDocument document, Element e, int offset, int start, int end)
    {
        String content = "";
        end = end - 1; // Small corrective factor, this pwant the whole element.
        if(offset == start || offset == start + 1)
        {
            // Get the element's entire contents.
            try 
            {
                content = document.getText(start + 1, end - start - 2);
            } 
            catch (BadLocationException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return null;
            }
            
            // Replace the element with empty parenthesis.
            try 
            {
                document.setOuterHTML(e, "<p class=" + typeSelect.getSelectedValue() + ">()</p>"); 
            } 
            catch (BadLocationException | IOException ex)
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return null;
            }
            System.out.println(content);
            return content;
        }
        // If we're right at the end, we don't want anything.
        else if (offset == end - 1 || offset == end)
        {
            System.out.println(offset + " " + end);
            // No need to grab content, there is none. No need to replace anything either.
            return content;
        }
        // If we're in the middle, get everything to the right of the offset, minus the final parenthesis.
        else
        {
            System.out.println("fizz");
            // Grab the content from the offset to just before the end, so we don't grab the closing brackets.
            try 
            {
                content = document.getText(offset, end - 1 - offset);
            } 
            catch (BadLocationException ex) 
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return null;
            }
            
            // Remove the content we grabbed from the current element by replacing it wholesale.
            try 
            {
                document.setOuterHTML(e, "<p class=" + typeSelect.getSelectedValue() + ">" + document.getText(start, offset - start) + ")</p>"); 
            } 
            catch (BadLocationException | IOException ex)
            {
                Logger.getLogger(writingFrame.class.getName()).log(Level.SEVERE, null, ex);
                return null;
            }
            
            return content;
        }
    }
    
    
    
    // March through entire script, and make sure certain factors are always correct.
    // Parentheticals should always have parenthesis. 
    // Page breaks should be at 1 page intervals
    // Returns a list of Scenes.
    private ArrayList<Scene> maintainScriptInvariables(DocumentFilter.FilterBypass fb) throws BadLocationException, IOException
    {
        HTMLDocument document = (HTMLDocument) textPane.getDocument();
        Position documentEnd = document.getEndPosition();
        int linesLeft = linesPerPage;
        
        int pageCount = 2;
        int i = 2;
        Paragraph para = new Paragraph(document, i);
        
        // Edge case: there is something before the first page break; which there shouldn't be.
        try
        {
            if(para.e.getAttributes().getAttribute("ID").toString().equals("1"))
                // If the first element in the document is the first page break, all's well.
                i = para.end + 1;
            else
            {
                document.insertBeforeStart(para.e, "<hr ID=\"1\"");
                i = document.getParagraphElement(i).getEndOffset() + 1;
            }
        }
        catch(NullPointerException ex)
        {
            // If the first element isn't even a page break, make sure it is.
            document.insertBeforeStart(para.e, "<hr ID=\"1\"");
            i = document.getParagraphElement(i).getEndOffset() + 1;
        }
        
       
        while(i < documentEnd.getOffset() - 1)
        {
            //System.out.println("linesLeft = " + linesLeft);
            //System.out.println(i + ", " + documentEnd.getOffset());
            if(document.getParagraphElement(i).getName().equals("p-implied"))
            {
                document.removeElement(document.getParagraphElement(i));
                continue;
            }
            
            // Calculate number of lines using greedy word wrapping.
            // Get length of given paragraph.
            para = new Paragraph(document, i);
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
            
            
            if(linesLeft - totalLines < 0)
            {
                System.out.println("Page break!");
                // This page cannot fit this paragraph.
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
            
            i = para.end + 1;
            
            
            
            
            
            
            
            
            
            
            
            // Get element line count, subtract from lines left
            // If lines left goes into negative, the elements (and connecting elements)
            // need to go on a new page.
            // Insert a spacer (to fill the linesLeft and a line seperator)
            // Reset lines left
            
            
            
            // Script invariables:
            // ** Parentheticals must always have parenthesis
            // ** Slug, transition, and character lines must always be capped
            // ** A spacer is always followed by a line seperator
            // ** A line seperator is always on the final line

            
            
            
        }
        
        return null;
    }
    
    
    private void exportToPDF() throws FileNotFoundException
    {
        // Replace in the inline display style sheet with a static one used exclusively for exporting.
        // NOTE:: This CSS file will need updating to get it looking right, text needs centered for one.
        String regex = "<style type=\"text\\/css\">[\\S\\s]*<\\/style>";
        String replace = "<link rel=\"stylesheet\" type=\"text/css\" href=\"exportStyleSheet.css\">";
        String output = textPane.getText().replaceAll(regex, replace);
        
        // NOTE:: I'll have to convert the Java Swing jank pagination to actual HTML pagination at this step, so that it exports correctly.
        // This will most likely involve taking everything between the <hr> lines, putting them into divs with a page-break-after tag, then messing
        // with page counters to get that in there as well.
        
        // Print to a PDF file
        // NOTE:: This is very temp, I'll have to update it to allow the user to choose the filename/export location and what-not.
        String dest = "test.pdf";
        HtmlConverter.convertToPdf(output, new FileOutputStream(dest));
    }
    
    
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton debug;
    private javax.swing.JSpinner fontSpinner;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel pageNumLabel;
    private javax.swing.JTextPane textPane;
    private javax.swing.JScrollPane textPaneScrollPane;
    private javax.swing.JPanel toolPanel;
    private javax.swing.JList<String> typeSelect;
    // End of variables declaration//GEN-END:variables
}

