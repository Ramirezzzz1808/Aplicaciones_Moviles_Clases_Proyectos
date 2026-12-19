package ec.edu.uta.fisei.bookmanager.domain.entities;

/**
 * Domain entity that represents a book managed by the application.
 * It intentionally contains no Android or persistence dependencies.
 */
public final class Book {
    private final int code;
    private final String author;
    private final String description;
    private final double price;

    public Book(String author, String description, double price) {
        this(0, author, description, price);
    }

    public Book(int code, String author, String description, double price) {
        this.code = code;
        this.author = author;
        this.description = description;
        this.price = price;
    }

    public int getCode() {
        return code;
    }

    public String getAuthor() {
        return author;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }
}
