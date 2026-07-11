module org.example.hygeiafrontend {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;

    requires com.google.gson;
    opens org.example.hygeiafrontend.models to com.google.gson;

    exports org.example.hygeiafrontend;
    exports org.example.hygeiafrontend.views;
}