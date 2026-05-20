package server.utility;


import common.components.StudyGroup;
import common.exceptions.ThereIsNoIdException;

import java.util.*;

/**
 * Класс управляющий коллекциями.
 *
 * @author DmitryNiz
 */
public class CollectionManager {
    private static final Set<String> passportIds = new HashSet<>();
    private Set<StudyGroup> collection = new LinkedHashSet<>();

    public static Set<String> getPassportIds() {
        return passportIds;
    }

    /**
     * @return коллекцию.
     */
    public Set<StudyGroup> getCollection() {
        return collection;
    }

    public void setCollection(Set<StudyGroup> collection) {
        this.collection = collection;
        for (StudyGroup studyGroup : collection) {
            if (studyGroup.getGroupAdmin() != null) {
                passportIds.add(studyGroup.getGroupAdmin().getPassportID());
            }
        }
    }

    public int add(StudyGroup element) {
        var maxId = collection.stream().filter(Objects::nonNull)
                .map(StudyGroup::getId)
                .mapToInt(Integer::intValue).max().orElse(0);
        var newId = maxId + 1;
        element.setId(newId);
        collection.add(element);
        if (element.getGroupAdmin() != null) {
            passportIds.add(element.getGroupAdmin().getPassportID());
        }
        return newId;
    }

    /**
     * Находит элемент коллекции по его ID.
     *
     * @param id ID необходимый для поиска.
     * @return элемент коллекции с заданным ID.
     * @throws ThereIsNoIdException когда в коллекции нет элемента с заданным ID.
     */
    public StudyGroup getElementById(int id) throws ThereIsNoIdException {
        for (StudyGroup studyGroup : collection) {
            if (studyGroup.getId() == id) {
                return studyGroup;
            }
        }
        throw new ThereIsNoIdException();
    }

    /**
     * @return максимальное ID элемента коллекции, увеличенное на 1.
     */
    public int getMaxId() {
        if (!collection.isEmpty()) {
            Optional<StudyGroup> element = collection.stream().max(Comparator.comparingInt(studyGroup -> studyGroup.getId()));
            return element.get().getId() + 1;
        }
        return 1;
    }
}
