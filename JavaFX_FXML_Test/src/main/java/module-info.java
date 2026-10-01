module pleasework.javafx_fxml_test {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    opens pleasework.javafx_fxml_test to javafx.fxml;
    exports pleasework.javafx_fxml_test;
}
