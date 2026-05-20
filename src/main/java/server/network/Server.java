package server.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.commands.*;
import server.utility.CollectionManager;
import server.utility.CommandManager;
import server.utility.DumpManager;
import server.utility.InfluxDBManager;

import java.io.IOException;
import java.net.BindException;
import java.net.PortUnreachableException;
import java.net.SocketException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Server {
    private static final Logger log = LoggerFactory.getLogger(Server.class);
    private static final int DEFAULT_PORT = 8080;
    private static boolean isNormalExit = false;


    public static void main(String[] args) {
        try {
            int serverPort;
            String filePath = System.getenv("STUDENTS_FILE_PATH");
            String port = System.getenv("PORT");


            if (filePath == null || filePath.isEmpty()) {
                log.error("Переменная окружения STUDENTS_FILE_PATH не задана!");
                System.exit(1);
            }
            if (port == null || port.isEmpty()) {
                log.warn("Используется дефолтный порт");
                serverPort = DEFAULT_PORT;
            } else {
                serverPort = Integer.parseInt(port);
            }

            CollectionManager collectionManager = new CollectionManager();
            DumpManager dumpManager = new DumpManager(filePath, collectionManager);
            dumpManager.readOutOfFile();


            CommandManager commandManager = new CommandManager();
            InfluxDBManager influxDBLoader = new InfluxDBManager(commandManager);
            commandManager.addNewElement("help", new Help(commandManager));
            commandManager.addNewElement("history", new History(commandManager));
            commandManager.addNewElement("add", new Add(collectionManager));
            commandManager.addNewElement("show", new Show(collectionManager));
            commandManager.addNewElement("info", new Info(collectionManager));
            commandManager.addNewElement("remove_by_id", new Remove(collectionManager));
            commandManager.addNewElement("remove_lower", new RemoveLower(collectionManager));
            commandManager.addNewElement("clear", new Clear(collectionManager));
            commandManager.addNewElement("update", new Update(collectionManager));
            commandManager.addNewElement("min_by_group_admin", new MinByGroupAdmin(collectionManager));
            commandManager.addNewElement("print_field_descending_students_count", new PrintFieldDescendingStudentsCount(collectionManager));
            commandManager.addNewElement("print_descending", new PrintDescending(collectionManager));
            commandManager.addNewElement("add_if_max", new AddIfMax(collectionManager));

            Runtime.getRuntime().addShutdownHook(
                    new Thread(() -> {
                        influxDBLoader.stopFlushing();
                        if (!isNormalExit) {
                            dumpManager.writeInFile();
                            log.warn("сервер принудительно завершил работу");
                        }
                    })
            );

            new Thread(() -> {
                Scanner scanner = new Scanner(System.in);
                try {
                    while (true) {
                        System.out.print("Введите команду:");
                        String command = scanner.nextLine().trim();
                        switch (command) {
                            case "save" -> {
                                dumpManager.writeInFile();
                                log.info("запись в файл успешна");
                            }
                            case "exit" -> {
                                log.info("завершение работы сервера");
                                isNormalExit = true;
                                System.exit(0);
                            }
                            default -> System.out.println("Неизвестная команда сервера");
                        }
                    }
                } catch (NoSuchElementException e) {
                    System.out.println("завершение работы сервера");
                    System.exit(0);
                }
            }).start();

            UDPServer server = new UDPServer(commandManager, serverPort);

            influxDBLoader.startFlushing();
            server.run();

        } catch (BindException e) {
            log.error("порт занят");
        } catch (PortUnreachableException e) {
            log.warn("Клиент отключился");
        } catch (SocketException e) {
            log.error("ошибка при открытии сокета");
        } catch (IOException e) {
            log.error("Ошибка при обработке сетевого пакета: " + e.getMessage());
        } catch (Exception e) {
            log.error("Критическая ошибка сервера " + e.getMessage());
        }
    }
}
