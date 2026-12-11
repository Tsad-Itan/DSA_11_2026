module com.example.sourceCode {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens DSA_GUI to javafx.fxml;
    exports DSA_GUI;
}