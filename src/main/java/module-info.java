module com.example.lab3 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.lab3 to javafx.fxml;
    exports com.example.lab3;
    exports com.example.lab3.Model;
    opens com.example.lab3.Model to javafx.fxml;
    exports com.example.lab3.Controller;
    opens com.example.lab3.Controller to javafx.fxml;
}