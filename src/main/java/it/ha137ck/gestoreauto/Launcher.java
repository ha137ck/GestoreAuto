package it.ha137ck.gestoreauto;

import javafx.application.Application;

public class Launcher {

    public static void main(String[] args) {
        // StageStyle.EXTENDED e HeaderBar sono "preview" in JavaFX 25: la proprietà va impostata prima che parta JavaFX
        // (per ./mvnw javafx:run la passa il pom.xml)
        System.setProperty("javafx.enablePreview", "true");
        System.setProperty("javafx.suppressPreviewWarning", "true");
        Application.launch(HelloApplication.class, args);
    }
}
