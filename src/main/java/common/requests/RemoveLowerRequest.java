package common.requests;

import common.components.StudyGroup;

public class RemoveLowerRequest extends Request {
    public final StudyGroup studyGroup;

    public RemoveLowerRequest(StudyGroup studyGroup) {
        super("remove_by_id");
        this.studyGroup = studyGroup;
    }
}
