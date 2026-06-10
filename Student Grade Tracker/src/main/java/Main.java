package main.java;

import main.java.controller.GradeTrackerController;
import main.java.server.WebServer;

/**
 * Application entry point — starts the web dashboard (MVC).
 *
 * Console demo: run main.java.view.App separately if you still want CLI output.
 */
public class Main {

    public static void main(String[] args) {
        try {
            GradeTrackerController controller = new GradeTrackerController();
            WebServer server = new WebServer(controller, WebServer.resolveWebRoot());
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
