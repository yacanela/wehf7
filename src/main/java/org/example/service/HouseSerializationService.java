package org.example.service;

import org.example.model.*;

import java.io.*;

public class HouseSerializationService {
    public static void serializeHouse(House house, OutputStream out) throws IOException {
        if (house == null) throw new IllegalArgumentException("House не может быть null");
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(house);
        }
    }

    public static House deserializeHouse(InputStream in) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(in)) {
            return (House) ois.readObject();
        }
    }
}
