import codecrafters.CodeCraftersRequestHandler;

import http.HttpConnectionHandler;
import http.HttpRequestHandler;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import tcp.TcpServer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

@Command(name = "http-server", mixinStandardHelpOptions = true)
public class Main implements Runnable {
    static final int DEFAULT_PORT = 4221;

    @Option(names = "--directory", description = "Directory to serve files from")
    private Path directory;

    @Option(
            names = "--port",
            description =
                    "TCP port to listen on (default: ${DEFAULT-VALUE}, 0 for an OS-assigned port)",
            defaultValue = "" + DEFAULT_PORT)
    private int port;

    TcpServer openServer() throws IOException {
        HttpRequestHandler codeCraftersRequestHandler = new CodeCraftersRequestHandler(directory);
        HttpConnectionHandler codeCraftersConnectionHandler =
                new HttpConnectionHandler(codeCraftersRequestHandler);
        TcpServer server = new TcpServer(codeCraftersConnectionHandler, port);
        server.bind();
        return server;
    }

    @Override
    public void run() {
        try (TcpServer server = openServer()) {
            server.run();
        } catch (IOException e) {
            throw new UncheckedIOException("I/O error while running TCP server.", e);
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
