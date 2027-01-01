/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package mfal.writerhawk;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.JFileChooser;

/**
 *
 * @author falcu
 */
public class WriterHawk {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        
        new text2Html().setVisible(true);
    }
    
    
    public static String openFile(javax.swing.JFrame parent)
    {
        try
        {
            String filePath = new File("").getCanonicalPath();
            JFileChooser j = new JFileChooser(new File(filePath + "\\src\\test\\java"));
            
            return switch(j.showOpenDialog(parent))
            {
                case JFileChooser.APPROVE_OPTION -> readFileToString(j.getSelectedFile());
                case JFileChooser.CANCEL_OPTION -> null;
                default -> readFileToString(new File("defaultScreenplayTemplate.html"));
            };
        }
        catch (IOException ex) 
        {
            System.getLogger(WriterHawk.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return null;
        }
    }
    
    public static String readFileToString(File input) throws IOException
    {
        return Files.readString(input.toPath());
    }
    
    public static String readFileToString_LEGACY(String filename)
    {
        System.out.println("Reading "+ filename);
        StringBuilder output = new StringBuilder();
        try(BufferedReader in = new BufferedReader(new FileReader(filename));)
        {
            String str;
            while ((str = in.readLine()) != null) 
            {
                output.append(str);
            }
            in.close();
        } 
        catch (IOException e) 
        {
            System.out.println("File failed to open, something fucked up.");
        }
        
        return output.toString();
    }
}
