package kz.gumar.password;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.stream.Collectors;

public final class WebServer {
    public static void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        PasswordAnalyzer analyzer = new PasswordAnalyzer();
        server.createContext("/api/check", e -> {
            try {
                if (!e.getRequestURI().getPath().equals("/api/check")) { send(e,404,"text/plain","Not found"); return; }
                if (!e.getRequestMethod().equals("POST")) { send(e,405,"text/plain","POST required"); return; }
                String origin = e.getRequestHeaders().getFirst("Origin");
                if (origin != null && !origin.equals("http://127.0.0.1:"+port) && !origin.equals("http://localhost:"+port)) { send(e,403,"text/plain","Forbidden"); return; }
                byte[] bytes = e.getRequestBody().readNBytes(4097);
                if (bytes.length > 4096) { send(e,413,"text/plain","Input too long"); return; }
                var r = analyzer.analyze(new String(bytes, StandardCharsets.UTF_8));
                String tips = r.tips().stream().map(WebServer::quote).collect(Collectors.joining(","));
                String json = String.format(Locale.ROOT,"{\"length\":%d,\"entropy\":%.2f,\"strength\":%s,\"common\":%b,\"lower\":%b,\"upper\":%b,\"digit\":%b,\"symbol\":%b,\"tips\":[%s]}", r.length(),r.entropy(),quote(r.strength()),r.common(),r.lower(),r.upper(),r.digit(),r.symbol(),tips);
                send(e,200,"application/json",json);
            } finally { e.close(); }
        });
        server.createContext("/", e -> {
            try {
                if (!e.getRequestMethod().equals("GET")) { send(e,405,"text/plain","GET required"); return; }
                if (!e.getRequestURI().getPath().equals("/")) { send(e,404,"text/plain","Not found"); return; }
                try (var in = WebServer.class.getResourceAsStream("/web/index.html")) {
                    if(in == null) { send(e,500,"text/plain","Missing resource"); return; }
                    send(e,200,"text/html",new String(in.readAllBytes(),StandardCharsets.UTF_8));
                }
            } finally { e.close(); }
        });
        server.start();
        System.out.println("Open http://127.0.0.1:"+port+" (Ctrl+C to stop)");
    }
    private static String quote(String s) { return "\"" + s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n") + "\""; }
    private static void send(HttpExchange e,int status,String type,String body) throws IOException {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type",type+"; charset=UTF-8");
        e.getResponseHeaders().set("Cache-Control","no-store");
        e.getResponseHeaders().set("X-Content-Type-Options","nosniff");
        e.sendResponseHeaders(status,data.length); e.getResponseBody().write(data);
    }
}
