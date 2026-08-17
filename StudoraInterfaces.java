import java.util.List;

// Custom Exception Handling
class StudoraException extends Exception {
    public StudoraException(String message) {
        super(message);
    }
}

// 1. Identifiable Interface
interface Identifiable {
    String getId();
}

// 2. Displayable Interface
interface Displayable {
    String getDisplayTitle();
    String getDetails();
}

// 3. Postable Interface
interface Postable extends Identifiable, Displayable {
    String getCategory();
    String getContact();
    String getDate();
    String getPosterDetails();
    boolean isSold();
    void setSold(boolean sold);
}

// 4. Pricable Interface
interface Pricable {
    double getPrice();
    boolean hasPrice();
}

// 5. Searchable Interface
interface Searchable<T> {
    List<T> searchByKeyword(String keyword);
}

// 6. ItemManager Interface
interface ItemManager<T extends Postable> extends Searchable<T> {
    void addItem(T item) throws StudoraException;
    List<T> getItemsByCategory(String category);
    List<T> getAllItems();
    void markAsSold(String id);
}