module pleasework.javafx_fxml_test {
    requires javafx.controls;
    requires javafx.fxml;

    opens pleasework.javafx_fxml_test to javafx.fxml;
    exports pleasework.javafx_fxml_test;
}
