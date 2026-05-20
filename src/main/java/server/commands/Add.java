package server.commands;


import common.requests.AddRequest;
import common.requests.Request;
import common.responses.AddResponse;
import common.responses.Response;
import server.utility.CollectionManager;

/**
 * Команда добавляет новый элемент в коллекцию.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class Add extends CollectionCommand {

    public Add(CollectionManager collectionManager) {
        super("add", "добавить новый элемент в коллекцию", collectionManager);
    }


    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        var addRequest = (AddRequest) request;
        try {
            var newId = getCollectionManager().add(addRequest.studyGroup);
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new AddResponse(null, newId);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new AddResponse(e.toString(), -1);
        }
    }
}
