import java.util.HashMap;
import java.util.Map;

class BookService {
    private final Map<String, Book> bookMap;

    public BookService() {
        this.bookMap = new HashMap<>();
        initializeBooks();
    }

    private void initializeBooks() {
        bookMap.put("978-1111", new Book("Война и мир", "Л.Н. Толстой", "978-1111"));
        bookMap.put("978-2222", new Book("Мастер и Маргарита", "М.А. Булгаков", "978-2222"));
        bookMap.put("978-3333", new Book("Преступление и наказание", "Ф.М. Достоевский", "978-3333"));
    }

    public void displayAllBooks() {
        System.out.println("Все книги:");
        if (bookMap.isEmpty()) {
            System.out.println("База данных книг пуста.");
            return;
        }
        for (Book book : bookMap.values()) {
            System.out.println(book);
        }
    }

}