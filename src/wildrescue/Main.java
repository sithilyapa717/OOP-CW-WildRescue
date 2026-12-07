package wildrescue;

import wildrescue.ui.ConsoleMenu;
import wildrescue.util.Logger;

// Program entry point
public class Main {
    public static void main(String[] args) {
        Logger.info("Program started.");
        try {
            ConsoleMenu menu = new ConsoleMenu();
            menu.run();
        } catch (IllegalStateException e) {
            System.out.println("Input was closed. Exiting.");
        }
        Logger.info("Program ended.");
    }
}
