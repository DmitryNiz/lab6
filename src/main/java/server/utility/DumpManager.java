package server.utility;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import common.components.StudyGroup;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;

public class DumpManager {
    private final String fileName;
    private final CollectionManager collectionManager;
    Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    public DumpManager(String fileName, CollectionManager collectionManager) {
        this.fileName = fileName;
        this.collectionManager = collectionManager;
    }

    /**
     * Записывает коллекцию в заданный .json файл.
     */
    public void writeInFile() {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(fileName))) {
            String json = gson.toJson(collectionManager.getCollection());
            bufferedWriter.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Считывает коллекцию с заданного .json файла.
     */
    public void readOutOfFile() {
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName))) {
            Type listType = new TypeToken<LinkedHashSet<StudyGroup>>() {
            }.getType();
            String line;
            String result = "";
            while ((line = bufferedReader.readLine()) != null) {
                result += line;
            }
            LinkedHashSet<StudyGroup> collection = gson.fromJson(result, listType);
            if (collection != null) {
                collectionManager.setCollection(collection);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (JsonSyntaxException e) {
            System.out.println("В вашем Json файле ошибка");
        }
    }
}
