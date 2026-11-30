
import database.Database;
import model.Kategori;
import repository.KategoriRepository;

public class TestRepository {
    public static void main(String[] args) {
        Database.initialize();

        KategoriRepository repo = new KategoriRepository();

        try {
            repo.tambah(new Kategori("Makan", "PENGELUARAN"));

            for (Kategori kategori : repo.ambilSemua()) {
                System.out.println(
                    kategori.getId() + " - " +
                    kategori.getNama() + " - " +
                    kategori.getJenis()
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
