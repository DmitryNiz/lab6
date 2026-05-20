package server.utility;

import com.influxdb.v3.client.InfluxDBClient;
import com.influxdb.v3.client.Point;
import com.influxdb.v3.client.write.WriteOptions;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public class InfluxDBManager {
    private final String host = System.getenv("HOST");
    private final char[] token = System.getenv("INFLUXDB_TOKEN").toCharArray();
    private final String database = "Metrics";
    private final CommandManager commandManager;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private InfluxDBClient client;

    public InfluxDBManager(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    public void writeInDB(InfluxDBClient client) {
        List<Point> points = new ArrayList<>();
        commandManager.getCommands().forEach((key, element) -> {
            points.add(Point.measurement("Metrics")
                    .setTag("Command", element.getName())
                    .setField("success", element.getMetricsManager().getSuccessCount())
                    .setField("failure", element.getMetricsManager().getFailureCount())
                    .setField("avgTime", element.getMetricsManager().getAverageTime())
                    .setTimestamp(Instant.now()));
        });
        try {
            if (!points.isEmpty()) {
                client.writePoints(points, new WriteOptions.Builder().database(database).build());
            }
        } catch (Exception e) {
            System.err.println("Failed to write data");
            e.printStackTrace();
        }
    }

    public void stopFlushing() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        if (client != null) {
            try {
                client.close();
            } catch (Exception e) {
                System.err.println("Error closing InfluxDB client");
            }
        }
    }

    public void queryData(InfluxDBClient client) {
        String sql = "SELECT \"Command\", MAX(\"success\"), MAX(\"failure\"), MAX(\"avgTime\") " +
                "FROM \"Metrics\" " +
                "WHERE \"time\" >= now() - interval '30 days' " +
                "GROUP BY \"Command\"";
        try (Stream<Object[]> stream = client.query(sql)) {
            stream.forEach(row -> {
                String command = (row[0] != null) ? row[0].toString() : "";
                String success = (row[1] != null) ? row[1].toString() : "";
                String failure = (row[2] != null) ? row[2].toString() : "";
                String avgTime = (row[3] != null) ? row[3].toString() : "";
                commandManager.getCommands().get(command).getMetricsManager().setMetrics(Integer.parseInt(success), Integer.parseInt(failure), Long.parseLong(avgTime));
            });
        } catch (Exception e) {
            System.err.println("Failed to query data");
            e.printStackTrace();
        }
    }

    public String getHost() {
        return host;
    }

    public char[] getToken() {
        return token;
    }

    public void startFlushing() {
        try {
            this.client = InfluxDBClient.getInstance(getHost(), getToken(), "Metrics");
            queryData(client);
            scheduler.scheduleAtFixedRate(() -> {
                writeInDB(client);
            }, 0, 30, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}