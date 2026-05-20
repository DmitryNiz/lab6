package common.requests;

public class RemoveRequest extends Request {
    public final int id;

    public RemoveRequest(int id) {
        super("remove_by_id");
        this.id = id;
    }
}
