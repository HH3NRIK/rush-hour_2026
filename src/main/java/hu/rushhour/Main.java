package hu.rushhour;

/** Entry point of the jar. Contains no business logic. */
public final class Main {

    private Main() {
    }

    /**
     * Starts the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Game.start(args);
    }
}
