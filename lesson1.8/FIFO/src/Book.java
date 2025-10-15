import java.util.UUID;

class Book {
    UUID id;
    String name;
    String author;
    String isbn;

    public Book() {
        this.id = UUID.randomUUID();
    }

    public Book(String name, String author, String isbn) {
        this();
        this.name = name;
        this.author = author;
        this.isbn = isbn;
    }

    @Override
    public String toString() {
        return String.format("ID: %s, Название: %s, Автор: %s, ISBN: %s",
                id.toString().substring(0, 8), name, author, isbn);
    }
}