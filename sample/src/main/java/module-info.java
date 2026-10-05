module pleasework.sample {
    requires javafx.controls;
    requires javafx.fxml;

    opens pleasework.sample to javafx.fxml;
    exports pleasework.sample;
}
