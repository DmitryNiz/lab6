package server.commands;

import common.requests.Request;
import common.responses.Response;

/**
 * интерфейс для всех комманд
 *
 * @author DmitryNiz
 */
public interface Executable {
    /**
     * Метод исполнения команды.
     *
     * @param request .
     */
    Response execute(Request request);
}
