package server.commands;


import common.components.StudyGroup;
import common.requests.AddIfMaxRequest;
import common.requests.Request;
import common.responses.AddIfMaxResponse;
import common.responses.Response;
import server.utility.CollectionManager;

/**
 * Команда добавляет новый элемент в коллекцию если его Hash больше чем у остальных ее элементов.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class AddIfMax extends CollectionCommand {
    public AddIfMax(CollectionManager collectionManager) {
        super("add_if_max", "добавить новый элемент в коллекцию", collectionManager);
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        var addIfMaxRequest = (AddIfMaxRequest) request;
        try {
            if (addIfMaxRequest.studyGroup.getValue() < getMaxGroup()) {
                var newId = getCollectionManager().add(addIfMaxRequest.studyGroup);
                getMetricsManager().success();
                getMetricsManager().addTime(System.nanoTime() - startTime);
                return new AddIfMaxResponse(null, newId, true);
            }
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new AddIfMaxResponse(null, -1, false);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new AddIfMaxResponse(e.toString(), -1, false);
        }
    }

    private int getMaxGroup() {
        return getCollectionManager().getCollection().stream()
                .mapToInt(StudyGroup::getValue)
                .max()
                .orElse(0);
    }
}
