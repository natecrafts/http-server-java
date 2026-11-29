import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import picocli.CommandLine;

import tcp.TcpServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class MainTest {
    @Test
    void shouldParsePortArgument() {
        int expectedPort = 8080;
        CommandLine cli = new CommandLine(new Main());
        cli.parseArgs("--port", Integer.toString(expectedPort));

        int portValue = cli.getCommandSpec().findOption("--port").getValue();
        assertEquals(expectedPort, portValue);
    }

    @Test
    void shouldUseDefaultPortWhenPortArgumentIsOmitted() {
        CommandLine cli = new CommandLine(new Main());
        cli.parseArgs();

        int port = cli.getCommandSpec().findOption("--port").getValue();
        assertEquals(Main.DEFAULT_PORT, port);
    }

    @Test
    void shouldServeRequestOnOsAssignedPort() throws Exception {
        Main main = new Main();
        new CommandLine(main).parseArgs("--port", "0");

        Future<Void> serverTask;
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
                TcpServer server = main.openServer();
                HttpClient client = HttpClient.newHttpClient()) {
            serverTask =
                    executor.submit(() -> {
                        server.run();
                        return null;
                    });

            URI uri = URI.create("http://127.0.0.1:" + server.getPort() + "/");
            HttpRequest request =
                    HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).build();
            HttpResponse<Void> response =
                    client.send(request, HttpResponse.BodyHandlers.discarding());
            assertEquals(200, response.statusCode());
        }

        // We call .get() outside the try-with-resource block. If we call .get() inside the block,
        // the server task can be blocked in listeningSocket.accept() until listeningSocket is
        // closed. If we instead call .get() inside the try-with-resource block, get() could wait
        // forever for the server which is still accepting connections. Instead, at this point,
        // the executor has already waited for the server task to finish before it is closed by the
        // try-with-resource. The .get() call here is effectively only meant to surface any
        // exception thrown by the server task.
        serverTask.get();
    }
}
