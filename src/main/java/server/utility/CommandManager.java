package server.utility;

import common.requests.Request;
import common.responses.Response;
import common.responses.ValidatePassIdResponse;
import server.commands.Command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс управляющий командами.
 *
 * @author DmitryNiz
 */
public class CommandManager {
    private final Map<String, Command> commands = new HashMap<>();
    private final List<String> History = new ArrayList<>();


    public Response detectCommand(Request request) {
        if (!request.name.equals("VALIDATE")) {
            var command = commands.get(request.name);
            addNewCommandToHistory(command);
            return command.execute(request);
        } else {
            return new ValidatePassIdResponse(null, CollectionManager.getPassportIds());
        }
    }

    /**
     * @return карта всех доступных команд
     */
    public Map<String, Command> getCommands() {
        return commands;
    }

    /**
     * @return список названий выполненных команд
     */
    public List<String> getHistory() {
        return History;
    }

    /**
     * Добавляет новую команду в реестр команд
     *
     * @param key     название команды
     * @param command объект команды
     */
    public void addNewElement(String key, Command command) {
        commands.put(key, command);
    }

    /**
     * Добавляет команду в историю выполненных команд
     *
     * @param command выполненная команда
     */
    public void addNewCommandToHistory(Command command) {
        History.add(command.getName());
    }
}
