package server.commands;

import common.components.StudyGroup;
import common.requests.Request;
import common.responses.PrintDescendingResponse;
import common.responses.Response;
import server.utility.CollectionManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Команда выводит элементы коллекции в порядке убывания.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class PrintDescending extends CollectionCommand {
    public PrintDescending(CollectionManager collectionManager) {
        super("print_descending", "вывести элементы коллекции в порядке убывания", collectionManager);
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new PrintDescendingResponse(null, getSortedCollection());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new PrintDescendingResponse(e.toString(), null);
        }
    }

    private List<StudyGroup> getSortedCollection() {
        return new ArrayList<>(getCollectionManager().getCollection())
                .stream()
                .filter(s -> s.getGroupAdmin() != null)
                .sorted(Comparator.comparing(s -> s.getGroupAdmin().getValue()))
                .collect(Collectors.toList());
    }
}
