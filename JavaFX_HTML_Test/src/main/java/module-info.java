module pleasework.javafx_html_test {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires jdk.jsobject;

    opens pleasework.javafx_html_test to javafx.fxml;
    exports pleasework.javafx_html_test;
}

    
//module pleasework.mavenproject1 {
//    requires javafx.controls;
//    requires javafx.fxml;
//    requires javafx.web;
//    requires jdk.jsobject;
//
//    opens pleasework.mavenproject1 to javafx.fxml;
//    exports pleasework.mavenproject1;
//}

