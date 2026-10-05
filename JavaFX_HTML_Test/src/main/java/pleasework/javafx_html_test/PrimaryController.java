package pleasework.javafx_html_test;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.web.HTMLEditor;

public class PrimaryController  {

    @FXML
    private HTMLEditor myHTML;
    @FXML
    private TextArea myText;
    
    @FXML
    public void initialize()
    {
        myText.setText("<html><head>foobar</head><body contenteditable=\"true\"></body></html>");
        myHTML.setHtmlText(myText.getText());
    }
    
    @FXML
    public void text2HTML()
    {
        System.out.println("text to HTML");
        myHTML.setHtmlText(myText.getText());
    }
    
    @FXML
    public void HTML2Text()
    {
        System.out.println("HTML to text");
        myText.setText(myHTML.getHtmlText());
    }
}
