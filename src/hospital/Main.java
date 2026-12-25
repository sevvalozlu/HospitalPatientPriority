package hospital;

import hospital.ui.ConsoleMenu;

/** Entry point of the application. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        new ConsoleMenu(System.in, System.out).run();
    }
}
