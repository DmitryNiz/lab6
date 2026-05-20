package server.commands;

import common.components.StudyGroup;
import common.exceptions.ElementIsNullException;
import common.requests.Request;
import common.responses.MinByGroupAdminResponse;
import common.responses.Response;
import server.utility.CollectionManager;

import java.util.Comparator;


/**
 * Команда выводит строковое представление объекта Hash поля groupAdmin которого наименьший,
 * не учитывая элементы, где поле groupAdmin null.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class MinByGroupAdmin extends CollectionCommand {

    public MinByGroupAdmin(CollectionManager collectionManager) {
        super("min_by_group_admin", "вывести любой объект из коллекции, значение поля groupAdmin которого является минимальным", collectionManager);
    }


    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        try {
            if (getGroupByMinAdmin() == null) throw new ElementIsNullException();
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new MinByGroupAdminResponse(null, getGroupByMinAdmin());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new MinByGroupAdminResponse(e.toString(), null);
        }
    }

    private StudyGroup getGroupByMinAdmin() {
        return getCollectionManager().getCollection().stream()
                .min(Comparator.comparing(studyGroup -> studyGroup.getGroupAdmin().getValue()))
                .orElse(null);
    }
}




