package com.bookstore.service;

import com.bookstore.model.Author;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import java.util.ArrayList;
import java.util.Date;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorServiceTest {

    @Test
    void listAuthors_shouldMapDocumentsAndFilterActiveWhenRequested() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);
        @SuppressWarnings("unchecked")
        FindIterable<Document> findIterable = mock(FindIterable.class);
        @SuppressWarnings("unchecked")
        MongoCursor<Document> cursor = mock(MongoCursor.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("authors")).thenReturn(collection);
        when(collection.find()).thenReturn(findIterable);
        when(findIterable.iterator()).thenReturn(cursor);

        Document activeAuthor = new Document("_id", new ObjectId("507f1f77bcf86cd799439011"))
                .append("name", "Kent Beck")
                .append("active", true)
                .append("createdAt", new Date(0))
                .append("updatedAt", new Date(1));

        Document inactiveAuthor = new Document("_id", new ObjectId("507f1f77bcf86cd799439012"))
                .append("name", "Retired Author")
                .append("active", false)
                .append("createdAt", new Date(0))
                .append("updatedAt", new Date(1));

        when(cursor.hasNext()).thenReturn(true, true, false);
        when(cursor.next()).thenReturn(activeAuthor, inactiveAuthor);

        AuthorService service = new AuthorService(() -> client);

        ArrayList<Author> all = service.listAuthors(false);

        when(cursor.hasNext()).thenReturn(true, true, false);
        when(cursor.next()).thenReturn(activeAuthor, inactiveAuthor);
        ArrayList<Author> activeOnly = service.listAuthors(true);

        assertEquals(2, all.size());
        assertEquals(1, activeOnly.size());
        assertEquals("Kent Beck", activeOnly.get(0).getName());
    }

    @Test
    void getAuthor_shouldReturnMappedEntityWhenFound() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);
        @SuppressWarnings("unchecked")
        FindIterable<Document> findIterable = mock(FindIterable.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("authors")).thenReturn(collection);
        when(collection.find(any(Document.class))).thenReturn(findIterable);

        Document document = new Document("_id", new ObjectId("507f1f77bcf86cd799439011"))
                .append("name", "Kent Beck")
                .append("active", true)
                .append("createdAt", new Date(0))
                .append("updatedAt", new Date(1));

        when(findIterable.first()).thenReturn(document);

        AuthorService service = new AuthorService(() -> client);
        Author author = service.getAuthor("507f1f77bcf86cd799439011");

        assertNotNull(author);
        assertEquals("Kent Beck", author.getName());
    }

    @Test
    void getAuthor_shouldReturnNullWhenIdMissing() {
        AuthorService service = new AuthorService(() -> mock(MongoClient.class));

        assertNull(service.getAuthor(""));
    }

    @Test
    void createAuthor_shouldInsertDocumentWithLifecycleFields() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("authors")).thenReturn(collection);

        AuthorService service = new AuthorService(() -> client);
        Date birthDate = new Date(0);

        Author created = service.createAuthor("Kent Beck", birthDate, "American", "kent@example.com");

        ArgumentCaptor<Document> captor = ArgumentCaptor.forClass(Document.class);
        verify(collection).insertOne(captor.capture());
        Document inserted = captor.getValue();

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("Kent Beck", inserted.getString("name")),
                () -> assertEquals(birthDate, inserted.getDate("birthDate")),
                () -> assertTrue(inserted.getBoolean("active")),
                () -> assertNotNull(inserted.getDate("createdAt")),
                () -> assertNotNull(inserted.getDate("updatedAt"))
        );
    }

    @Test
    void softDelete_shouldReturnNullWhenAuthorMissing() {
        AuthorService service = new AuthorService(() -> mock(MongoClient.class));
        AuthorService spy = org.mockito.Mockito.spy(service);
        doReturn(null).when(spy).getAuthor("missing");

        assertNull(spy.softDeleteAuthor("missing"));
    }

    @Test
    void softDelete_shouldMarkAuthorInactiveAndUpdateTimestamp() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("authors")).thenReturn(collection);

        AuthorService service = new AuthorService(() -> client);
        AuthorService spy = org.mockito.Mockito.spy(service);
        Author existing = new Author();
        existing.setId("507f1f77bcf86cd799439011");
        existing.setActive(true);
        doReturn(existing).when(spy).getAuthor("507f1f77bcf86cd799439011");

        Author deleted = spy.softDeleteAuthor("507f1f77bcf86cd799439011");

        ArgumentCaptor<Document> filterCaptor = ArgumentCaptor.forClass(Document.class);
        ArgumentCaptor<Document> updateCaptor = ArgumentCaptor.forClass(Document.class);
        verify(collection).updateOne(filterCaptor.capture(), updateCaptor.capture());

        Document update = updateCaptor.getValue().get("$set", Document.class);
        assertAll(
                () -> assertNotNull(deleted),
                () -> assertFalse(deleted.isActive()),
                () -> assertEquals("507f1f77bcf86cd799439011", filterCaptor.getValue().getObjectId("_id").toHexString()),
                () -> assertFalse(update.getBoolean("active")),
                () -> assertNotNull(update.getDate("updatedAt"))
        );
    }
}
