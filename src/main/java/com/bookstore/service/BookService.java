package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.mongodb.client.*;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.function.Supplier;

import static com.bookstore.model.Category.STATIC_CATEGORIES;

public class BookService {
    private static final String MONGO_URI = "mongodb://mongodb:27017";
    private static final String DATABASE_NAME = "bookstore";
    private static final String COLLECTION_NAME = "books";

    private final Supplier<MongoClient> clientSupplier;

    public BookService() {
        this(() -> MongoClients.create(MONGO_URI));
    }

    BookService(Supplier<MongoClient> clientSupplier) {
        this.clientSupplier = clientSupplier;
    }

    public ArrayList<Book> getBookList(String category) {
        return getBookList(category, null);
    }

    public ArrayList<Book> getBookList(String category, String authorId) {
        ArrayList<Book> books = listBooks();
        int categoryId = resolveCategoryId(category);

        ArrayList<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (matchesCategory(book, categoryId) && matchesAuthor(book, authorId)) {
                result.add(book);
            }
        }

        return result;
    }

    public ArrayList<Book> listBooks() {
        ArrayList<Book> books = new ArrayList<>();
        try (MongoClient client = clientSupplier.get()) {
            MongoCollection<Document> collection = getCollection(client);
            for (Document document : collection.find()) {
                books.add(mapBook(document));
            }
        }

        return books;
    }

    public Book upsertBook(String id, String title, String author, String authorId, String categoryId, int quantity, String description, String language, boolean active, Date inactiveDate, String publisher, Date publisherDate) {
        Book book = new Book();
        String bookId = id != null && !id.isBlank() ? id : new ObjectId().toHexString();
        Date effectiveInactiveDate = inactiveDate;

        if (!active && effectiveInactiveDate == null) {
            effectiveInactiveDate = new Date();
        }

        book.setId(bookId);
        book.setTitle(title);
        book.setAuthor(author);
        book.setAuthorId(authorId);
        if (categoryId != null) {
            Category category = validateCategory(categoryId);
            if (category != null) {
                book.setCategoryId(category.getId());
            }
        }
        book.setQuantity(quantity);
        book.setDescription(description);
        book.setLanguage(language);
        book.setActive(active);
        book.setInactiveDate(effectiveInactiveDate);
        book.setPublisher(publisher);
        book.setPublisherDate(publisherDate);

        try (MongoClient client = clientSupplier.get()) {
            MongoCollection<Document> collection = getCollection(client);

            if (id == null || id.isBlank()) {
                collection.insertOne(buildInsertDocument(book));
            } else {
                collection.updateOne(new Document("_id", new ObjectId(book.getId())), new Document("$set", buildUpdateDocument(book)));
            }
        }

        return book;
    }

    public Category validateCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }

        for (Category c : STATIC_CATEGORIES) {
            if (c.getName().equals(category)) {
                return c;
            }
        }

        return null;
    }

    public Book getBook(String id, String name, String authorId) {
        ArrayList<Book> books = listBooks();

        if (id != null && !id.isBlank()) {
            for (Book book : books) {
                if (id.equals(book.getId())) {
                    return book;
                }
            }
        }

        if (name != null && !name.isBlank()) {
            for (Book book : books) {
                if (name.equals(book.getTitle())) {
                    return book;
                }
            }
        }

        if (authorId != null && !authorId.isBlank()) {
            for (Book book : books) {
                if (authorId.equals(book.getAuthorId()) || authorId.equals(book.getAuthor())) {
                    return book;
                }
            }
        }

        return null;

    }

    private int resolveCategoryId(String category) {
        Category categoryMatch = validateCategory(category);
        return categoryMatch != null ? categoryMatch.getId() : 0;
    }

    private MongoCollection<Document> getCollection(MongoClient client) {
        MongoDatabase database = client.getDatabase(DATABASE_NAME);
        return database.getCollection(COLLECTION_NAME);
    }

    private Book mapBook(Document document) {
        Book book = new Book();
        book.setId(document.getObjectId("_id").toHexString());
        book.setTitle(document.getString("title"));
        book.setAuthor(document.getString("author"));
        book.setAuthorId(document.getString("authorId"));

        Integer quantity = document.getInteger("quantity");
        book.setQuantity(quantity != null ? quantity : 0);

        Integer categoryId = document.getInteger("categoryId");
        book.setCategoryId(categoryId != null ? categoryId : 0);
        book.setDescription(document.getString("description"));
        book.setLanguage(document.getString("language"));
        book.setActive(document.getBoolean("active", false));
        book.setInactiveDate(document.getDate("inactiveDate"));
        book.setPublisher(document.getString("publisher"));
        book.setPublisherDate(document.getDate("publisherDate"));
        return book;
    }

    private Document buildInsertDocument(Book book) {
        return new Document("_id", new ObjectId(book.getId()))
                .append("title", book.getTitle())
                .append("author", book.getAuthor())
                .append("authorId", book.getAuthorId())
                .append("categoryId", book.getCategoryId())
                .append("quantity", book.getQuantity())
                .append("description", book.getDescription())
                .append("language", book.getLanguage())
                .append("active", book.isActive())
                .append("inactiveDate", book.getInactiveDate())
                .append("publisher", book.getPublisher())
                .append("publisherDate", book.getPublisherDate());
    }

    private Document buildUpdateDocument(Book book) {
        return new Document("quantity", book.getQuantity())
                .append("active", book.isActive())
                .append("inactiveDate", book.getInactiveDate())
                .append("authorId", book.getAuthorId());
    }

    private boolean matchesCategory(Book book, int categoryId) {
        if (categoryId <= 0) {
            return true;
        }

        return book.getCategoryId() == categoryId;
    }

    private boolean matchesAuthor(Book book, String authorId) {
        if (authorId == null || authorId.isBlank()) {
            return true;
        }

        return authorId.equals(book.getAuthorId()) || authorId.equals(book.getAuthor());
    }
}
