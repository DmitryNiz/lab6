package server.commands;

import common.exceptions.ThereIsNoIdException;
import common.requests.Request;
import common.requests.UpdateRequest;
import common.responses.Response;
import common.responses.UpdateResponse;
import server.utility.CollectionManager;


public class Update extends CollectionCommand {
    public Update(CollectionManager collectionManager) {
        super("update", "обновить значение элемента коллекции, id которого равен заданному", collectionManager);
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        var updateRequest = (UpdateRequest) request;
        try {
            getCollectionManager().getPassportIds().remove(getCollectionManager().getElementById(updateRequest.id).getGroupAdmin().getPassportID());
            getCollectionManager().getCollection().remove(getCollectionManager().getElementById(updateRequest.id));
            updateRequest.studyGroup.setId(updateRequest.id);
            getCollectionManager().getCollection().add(updateRequest.studyGroup);
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new UpdateResponse(null);
        } catch (ThereIsNoIdException e) {
            getMetricsManager().failure();
            return new UpdateResponse("Введено неправильное ID");
        } catch (Exception e) {
            getMetricsManager().failure();
            return new UpdateResponse(e.toString());
        }
    }
}
