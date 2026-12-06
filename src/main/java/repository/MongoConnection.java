package repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConnection {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";

    private static final MongoClient client = MongoClients.create(CONNECTION_STRING);

    public static MongoDatabase database() {
        return client.getDatabase("oms");
    }

    public static void close() {
        client.close();
    }
}
