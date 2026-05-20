package server.commands;


import common.requests.Request;
import common.responses.ClearResponse;
import common.responses.Response;
import server.utility.CollectionManager;

/**
 * Команда удаляющая все элементы из коллекции.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class Clear extends CollectionCommand {

    public Clear(CollectionManager collectionManager) {
        super("clear", "очистить коллекцию", collectionManager);
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        try {
            getCollectionManager().getCollection().clear();
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new ClearResponse(null);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new ClearResponse(e.toString());
        }
    }
}
