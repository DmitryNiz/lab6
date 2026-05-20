package server.commands;

import common.exceptions.ThereIsNoIdException;
import common.requests.RemoveRequest;
import common.requests.Request;
import common.responses.RemoveResponse;
import common.responses.Response;
import server.utility.CollectionManager;


public class Remove extends CollectionCommand {
    public Remove(CollectionManager collectionManager) {
        super("remove_by_id", "удалить элемент из коллекции по его id", collectionManager);
    }


    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        var removeRequest = (RemoveRequest) request;
        try {
            getCollectionManager().getCollection().remove(getCollectionManager().getElementById(removeRequest.id));
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new RemoveResponse(null);
        } catch (ThereIsNoIdException e) {
            getMetricsManager().failure();
            return new RemoveResponse("Введено неправильное ID");
        } catch (Exception e) {
            getMetricsManager().failure();
            return new RemoveResponse(e.toString());
        }
    }
}
