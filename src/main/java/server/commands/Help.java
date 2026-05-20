package server.commands;


import common.requests.Request;
import common.responses.HelpResponse;
import common.responses.Response;
import server.utility.CommandManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Команда выводящая имя и описание всех команд.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see client.commands.Command
 */
public class Help extends Command {
    private final CommandManager commandManager;

    public Help(CommandManager commandManager) {
        super("help", "вывести справку по доступным командам");
        this.commandManager = commandManager;
    }

    @Override
    public Response execute(Request request) {
        long startTime = System.nanoTime();
        try {
            Map<String, String> map = getMapOfCommands();
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new HelpResponse(null, map);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new HelpResponse(e.toString(), null);
        }
    }

    private Map<String, String> getMapOfCommands() {
        Map<String, String> map = new HashMap<>();
        commandManager.getCommands().forEach((key, element) -> {
            map.put(element.getName(), element.getDescription());
        });
        return map;
    }
}
