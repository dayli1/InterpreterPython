module ru.medvedev.interpreter {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.compiler;


    opens ru.medvedev.interpreter to javafx.fxml;
    exports ru.medvedev.interpreter;
}