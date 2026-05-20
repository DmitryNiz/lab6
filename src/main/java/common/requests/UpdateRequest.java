package common.requests;

import common.components.StudyGroup;

public class UpdateRequest extends Request {
    public final int id;
    public final StudyGroup studyGroup;

    public UpdateRequest(int id, StudyGroup studyGroup) {
        super("update");
        this.id = id;
        this.studyGroup = studyGroup;
    }

}
