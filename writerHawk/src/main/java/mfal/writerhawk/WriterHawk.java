/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package mfal.writerhawk;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 *
 * @author falcu
 */
public class WriterHawk {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        
        new text2Html().setVisible(true);
    }
    
    public static String readFileToString(String filename)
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
