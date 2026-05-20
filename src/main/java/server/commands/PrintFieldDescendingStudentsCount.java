package server.commands;

import common.components.StudyGroup;
import common.requests.Request;
import common.responses.PrintFieldDescendingStudentsCountResponse;
import common.responses.Response;
import server.utility.CollectionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Команда выводит значения поля studentsCount всех элементов в порядке убывания.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class PrintFieldDescendingStudentsCount extends CollectionCommand {

    public PrintFieldDescendingStudentsCount(CollectionManager collectionManager) {
        super("print_field_descending_students_count", "вывести значения поля studentsCount всех элементов в порядке убывания", collectionManager);
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new PrintFieldDescendingStudentsCountResponse(null, getSortedCollection());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new PrintFieldDescendingStudentsCountResponse(e.toString(), null);
        }
    }

    private List<Integer> getSortedCollection() {
        return new ArrayList<>(getCollectionManager().getCollection())
                .stream()
                .map(StudyGroup::getStudentsCount)
                .sorted()
                .collect(Collectors.toList());
    }
}
