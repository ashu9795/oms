package repository;

import org.bson.Document;
import com.mongodb.client.MongoCollection;

public class MongoHello {
    public static void main(String[] args) {
        MongoCollection<Document> test = repository.MongoConnection.database().getCollection("test");
        test.insertOne(new Document("hello", "world"));
        System.out.println(test.countDocuments());
        repository.MongoConnection.close();
    }
}