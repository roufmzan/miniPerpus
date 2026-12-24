module com.example.miniperpus {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.miniperpus to javafx.fxml;
    exports com.example.miniperpus;
}