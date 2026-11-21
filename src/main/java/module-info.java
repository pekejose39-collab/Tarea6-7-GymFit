module es.gymfit {
    requires javafx.controls;
    requires javafx.fxml;

    opens es.gymfit to javafx.fxml;
    exports es.gymfit;
}
