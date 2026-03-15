module com.example.rs {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.rs to javafx.fxml;
    exports com.example.rs;
}