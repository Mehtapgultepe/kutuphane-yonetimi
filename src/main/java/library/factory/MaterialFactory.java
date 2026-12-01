package library.factory;

import library.model.Book;
import library.model.Dvd;
import library.model.Magazine;
import library.model.Material;
import library.model.MaterialType;
import library.util.Require;

/** Factory kalıbı: istemci hangi alt sınıfın oluşturulacağını bilmek zorunda kalmaz. */
public class MaterialFactory {

    public Material create(MaterialType type, String id, String title) {
        Require.nonNull(type, "Materyal türü");
        return switch (type) {
            case BOOK -> new Book(id, title);
            case DVD -> new Dvd(id, title);
            case MAGAZINE -> new Magazine(id, title);
        };
    }
}
