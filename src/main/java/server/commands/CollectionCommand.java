package server.commands;


import server.utility.CollectionManager;

/**
 * Класс описывающий команды работающие с коллекцией.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see Command
 */
public class CollectionCommand extends Command {
    private final CollectionManager collectionManager;

    public CollectionCommand(String name, String description, CollectionManager collectionManager) {
        super(name, description);
        this.collectionManager = collectionManager;
    }

    /**
     * @return экземпляр класса CollectionManager в котором храниться коллекция элементов
     */
    public CollectionManager getCollectionManager() {
        return collectionManager;
    }
}
