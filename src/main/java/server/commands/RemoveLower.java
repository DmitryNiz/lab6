package server.commands;

import common.requests.RemoveLowerRequest;
import common.requests.Request;
import common.responses.RemoveLowerResponse;
import common.responses.Response;
import server.utility.CollectionManager;

/**
 * Команда задает элемент и удаляет все элементы коллекции, Hash которых меньше его.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class RemoveLower extends CollectionCommand {
    public RemoveLower(CollectionManager collectionManager) {
        super("remove_by_id", "удалить из коллекции все элементы, меньшие, чем заданный", collectionManager);
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        RemoveLowerRequest removeLowerRequest = (RemoveLowerRequest) request;
        try {
            getCollectionManager().getCollection()
                    .removeIf(group -> group.getValue() < removeLowerRequest.studyGroup.getValue());
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new RemoveLowerResponse(null);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new RemoveLowerResponse(e.toString());
        }
    }
}