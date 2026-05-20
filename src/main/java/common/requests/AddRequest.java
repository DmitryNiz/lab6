package common.requests;

import common.components.StudyGroup;

public class AddRequest extends Request {
    public final StudyGroup studyGroup;

    public AddRequest(StudyGroup studyGroup) {
        super("add");
        this.studyGroup = studyGroup;
    }
}
