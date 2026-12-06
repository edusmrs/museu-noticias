module inf.fontoura.noticias {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens inf.fontoura.noticias.controller to javafx.fxml;

    exports inf.fontoura.noticias;
}
