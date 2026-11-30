import database.Database;
import repository.DatabaseInitializer;

public class Main {

    public static void main(String[] args) {
        Database.initialize();
        DatabaseInitializer.initialize();
    }
}