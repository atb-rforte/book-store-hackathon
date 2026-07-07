package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookServiceTest {

    @Test
    void listBooks_shouldMapMongoDocumentsToBooks() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);
        @SuppressWarnings("unchecked")
        com.mongodb.client.FindIterable<Document> findIterable = mock(com.mongodb.client.FindIterable.class);
        @SuppressWarnings("unchecked")
        MongoCursor<Document> cursor = mock(MongoCursor.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("books")).thenReturn(collection);
        when(collection.find()).thenReturn(findIterable);

        Document first = new Document("_id", new ObjectId("507f1f77bcf86cd799439011"))
                .append("title", "Clean Code")
                .append("author", "Robert C. Martin")
            .append("authorId", "author-1")
                .append("quantity", 5)
                .append("categoryId", 6)
                .append("description", "Agile software craftsmanship")
                .append("language", "English")
                .append("active", true)
                .append("inactiveDate", new Date(0))
                .append("publisher", "Prentice Hall")
                .append("publisherDate", new Date(1));

        Document second = new Document("_id", new ObjectId("507f1f77bcf86cd799439012"))
                .append("title", "Refactoring")
                .append("author", "Martin Fowler");

        when(findIterable.iterator()).thenReturn(cursor);
        when(cursor.hasNext()).thenReturn(true, true, false);
        when(cursor.next()).thenReturn(first, second);

        BookService service = new BookService(() -> client);

        ArrayList<Book> books = service.listBooks();

        assertEquals(2, books.size());
        assertAll(
                () -> assertEquals("507f1f77bcf86cd799439011", books.get(0).getId()),
                () -> assertEquals("Clean Code", books.get(0).getTitle()),
                () -> assertEquals("author-1", books.get(0).getAuthorId()),
                () -> assertEquals(5, books.get(0).getQuantity()),
                () -> assertEquals(6, books.get(0).getCategoryId()),
                () -> assertTrue(books.get(0).isActive()),
                () -> assertEquals("507f1f77bcf86cd799439012", books.get(1).getId()),
                () -> assertEquals(0, books.get(1).getQuantity()),
                () -> assertEquals(0, books.get(1).getCategoryId()),
                () -> assertTrue(!books.get(1).isActive())
        );

        verify(client).close();
    }

    @Test
    void getBookList_shouldFilterByKnownCategory() {
        BookService service = new BookService(() -> mock(MongoClient.class));
        Book programmingBook = new Book();
        programmingBook.setId("1");
        programmingBook.setTitle("Effective Java");
        programmingBook.setCategoryId(6);

        Book fictionBook = new Book();
        fictionBook.setId("2");
        fictionBook.setTitle("The Hobbit");
        fictionBook.setCategoryId(1);

        BookService spy = org.mockito.Mockito.spy(service);
        doReturn(new ArrayList<>(List.of(programmingBook, fictionBook))).when(spy).listBooks();

        ArrayList<Book> result = spy.getBookList("Programming", null);

        assertEquals(1, result.size());
        assertEquals("Effective Java", result.get(0).getTitle());
    }

    @Test
    void getBookList_shouldFilterByAuthor() {
        BookService service = new BookService(() -> mock(MongoClient.class));
        Book first = new Book();
        first.setId("1");
        first.setTitle("First");
        first.setAuthorId("author-1");

        Book second = new Book();
        second.setId("2");
        second.setTitle("Second");
        second.setAuthorId("author-2");

        BookService spy = org.mockito.Mockito.spy(service);
        doReturn(new ArrayList<>(List.of(first, second))).when(spy).listBooks();

        ArrayList<Book> result = spy.getBookList(null, "author-2");

        assertEquals(1, result.size());
        assertEquals("Second", result.get(0).getTitle());
    }

    @Test
    void getBook_shouldPreferIdOverNameAndUseEqualsComparison() {
        BookService service = new BookService(() -> mock(MongoClient.class));
        Book byId = new Book();
        byId.setId("id-1");
        byId.setTitle("Duplicate title");

        Book byName = new Book();
        byName.setId("id-2");
        byName.setTitle("Duplicate title");

        BookService spy = org.mockito.Mockito.spy(service);
        doReturn(new ArrayList<>(List.of(byId, byName))).when(spy).listBooks();

        Book result = spy.getBook("id-1", "Duplicate title", null);

        assertSame(byId, result);
    }

    @Test
    void getBook_shouldReturnNullWhenNothingMatches() {
        BookService service = new BookService(() -> mock(MongoClient.class));
        BookService spy = org.mockito.Mockito.spy(service);
        doReturn(new ArrayList<>()).when(spy).listBooks();

        assertNull(spy.getBook("missing", "unknown", null));
    }

    @Test
    void validateCategory_shouldReturnKnownCategoryOrNull() {
        BookService service = new BookService(() -> mock(MongoClient.class));

        Category category = service.validateCategory("Programming");

        assertAll(
                () -> assertNotNull(category),
                () -> assertEquals(6, category.getId()),
                () -> assertNull(service.validateCategory("Unknown"))
        );
    }

    @Test
    void upsertBook_shouldInsertDocumentWhenCreating() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("books")).thenReturn(collection);

        BookService service = new BookService(() -> client);
        Date publisherDate = new Date(1);

        Book created = service.upsertBook(
                null,
                "Domain-Driven Design",
                "Eric Evans",
            "author-1",
                "Programming",
                3,
                "Strategic design",
                "English",
                true,
                null,
                "Addison-Wesley",
                publisherDate);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(collection).insertOne(documentCaptor.capture());

        Document document = documentCaptor.getValue();

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals(created.getId(), document.getObjectId("_id").toHexString()),
                () -> assertEquals("Domain-Driven Design", document.getString("title")),
                () -> assertEquals("author-1", document.getString("authorId")),
                () -> assertEquals(6, document.getInteger("categoryId")),
                () -> assertEquals(publisherDate, document.getDate("publisherDate"))
        );
    }

    @Test
    void upsertBook_shouldUpdateInactiveDateWhenDeactivatingExistingBook() {
        MongoClient client = mock(MongoClient.class);
        MongoDatabase database = mock(MongoDatabase.class);
        @SuppressWarnings("unchecked")
        MongoCollection<Document> collection = mock(MongoCollection.class);

        when(client.getDatabase("bookstore")).thenReturn(database);
        when(database.getCollection("books")).thenReturn(collection);

        BookService service = new BookService(() -> client);

        Book updated = service.upsertBook(
                "507f1f77bcf86cd799439011",
                null,
                null,
            "author-2",
                null,
                7,
                null,
                null,
                false,
                null,
                null,
                null);

        ArgumentCaptor<Document> updateFilterCaptor = ArgumentCaptor.forClass(Document.class);
        ArgumentCaptor<Document> updateDocumentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(collection).updateOne(updateFilterCaptor.capture(), updateDocumentCaptor.capture());

        Document updateFilter = updateFilterCaptor.getValue();
        Document updateDocument = updateDocumentCaptor.getValue().get("$set", Document.class);

        assertAll(
                () -> assertEquals("507f1f77bcf86cd799439011", updateFilter.getObjectId("_id").toHexString()),
                () -> assertEquals(7, updateDocument.getInteger("quantity")),
                () -> assertEquals("author-2", updateDocument.getString("authorId")),
                () -> assertTrue(!updateDocument.getBoolean("active")),
                () -> assertNotNull(updateDocument.getDate("inactiveDate")),
                () -> assertNotNull(updated.getInactiveDate())
        );
    }
}