module za.net.naturalapps1000.retrocalc {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    opens za.net.naturalapps1000.retrocalc to javafx.fxml;
    exports za.net.naturalapps1000.retrocalc;
}
