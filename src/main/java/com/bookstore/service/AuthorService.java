package com.bookstore.service;

import com.bookstore.model.Author;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import java.util.ArrayList;
import java.util.Date;
import java.util.function.Supplier;
import org.bson.Document;
import org.bson.types.ObjectId;

public class AuthorService {
    private static final String MONGO_URI = "mongodb://mongodb:27017";
    private static final String DATABASE_NAME = "bookstore";
    private static final String COLLECTION_NAME = "authors";

    private final Supplier<MongoClient> clientSupplier;

    public AuthorService() {
        this(() -> MongoClients.create(MONGO_URI));
    }

    AuthorService(Supplier<MongoClient> clientSupplier) {
        this.clientSupplier = clientSupplier;
    }

    public ArrayList<Author> listAuthors(Boolean activeOnly) {
        ArrayList<Author> authors = new ArrayList<>();

        try (MongoClient client = clientSupplier.get()) {
            MongoCollection<Document> collection = getCollection(client);
            for (Document document : collection.find()) {
                Author author = mapAuthor(document);
                if (!Boolean.TRUE.equals(activeOnly) || author.isActive()) {
                    authors.add(author);
                }
            }
        }

        return authors;
    }

    public Author getAuthor(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }

        try (MongoClient client = clientSupplier.get()) {
            MongoCollection<Document> collection = getCollection(client);
            Document document = collection.find(new Document("_id", new ObjectId(id))).first();
            return document != null ? mapAuthor(document) : null;
        }
    }

    public Author createAuthor(String name, Date birthDate, String nationality, String email) {
        Date now = new Date();
        Author author = new Author();
        author.setId(new ObjectId().toHexString());
        author.setName(name);
        author.setBirthDate(birthDate);
        author.setNationality(nationality);
        author.setEmail(email);
        author.setActive(true);
        author.setCreatedAt(now);
        author.setUpdatedAt(now);

        try (MongoClient client = clientSupplier.get()) {
            MongoCollection<Document> collection = getCollection(client);
            collection.insertOne(buildInsertDocument(author));
        }

        return author;
    }

    public Author softDeleteAuthor(String id) {
        Author existing = getAuthor(id);
        if (existing == null) {
            return null;
        }

        Date now = new Date();
        existing.setActive(false);
        existing.setUpdatedAt(now);

        try (MongoClient client = clientSupplier.get()) {
            MongoCollection<Document> collection = getCollection(client);
            collection.updateOne(
                    new Document("_id", new ObjectId(existing.getId())),
                    new Document("$set", new Document("active", false).append("updatedAt", now)));
        }

        return existing;
    }

    private MongoCollection<Document> getCollection(MongoClient client) {
        MongoDatabase database = client.getDatabase(DATABASE_NAME);
        return database.getCollection(COLLECTION_NAME);
    }

    private Author mapAuthor(Document document) {
        Author author = new Author();
        author.setId(document.getObjectId("_id").toHexString());
        author.setName(document.getString("name"));
        author.setBirthDate(document.getDate("birthDate"));
        author.setNationality(document.getString("nationality"));
        author.setEmail(document.getString("email"));
        author.setActive(document.getBoolean("active", true));
        author.setCreatedAt(document.getDate("createdAt"));
        author.setUpdatedAt(document.getDate("updatedAt"));
        return author;
    }

    private Document buildInsertDocument(Author author) {
        return new Document("_id", new ObjectId(author.getId()))
                .append("name", author.getName())
                .append("birthDate", author.getBirthDate())
                .append("nationality", author.getNationality())
                .append("email", author.getEmail())
                .append("active", author.isActive())
                .append("createdAt", author.getCreatedAt())
                .append("updatedAt", author.getUpdatedAt());
    }
}
