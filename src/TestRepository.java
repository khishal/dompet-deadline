
import database.Database;
import repository.DatabaseInitializer;
import repository.KategoriRepository;
import model.Kategori;

public class TestRepository {
    public static void main(String[] args) {
        Database.initialize();
        DatabaseInitializer.initialize();

        KategoriRepository repo = new KategoriRepository();

        try {
            System.out.println("=== DATA KATEGORI ===");

            for (Kategori kategori : repo.ambilSemua()) {
                System.out.println(
                    kategori.getId() + " - " +
                    kategori.getNama() + " - " +
                    kategori.getJenis()
                );
            }

            System.out.println("=== TOTAL KATEGORI ===");
            System.out.println(repo.ambilSemua().size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
