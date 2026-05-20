package common.requests;

import common.components.StudyGroup;

public class AddIfMaxRequest extends Request {
    public final StudyGroup studyGroup;

    public AddIfMaxRequest(StudyGroup studyGroup) {
        super("add");
        this.studyGroup = studyGroup;
    }
}
