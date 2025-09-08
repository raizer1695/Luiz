package AtvdLuiz;

//Bibliotecas usadas
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class App {
    //porta do servidor
    static final int PORT = 8080;
    //nome do arquivo que guarda as tarefas
    static final String CSV = "data_tasks.csv";
    //quantidade máxima de tarefas
    static final int MAX = 5000;

    static String[] ids = new String[MAX];
    static String[] titulos = new String[MAX];
    static String[] descrs = new String[MAX];
    static int[] status = new int[MAX];     // 0 TODO, 1 DOING, 2 DONE
    static long[] criados = new long[MAX];
    static int n = 0; //quantidade de tarefas

    public static void main(String[] args) throws Exception {
        //carrega as tarefas do CSV
        carregar();
        //cria o servidor
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        //rotas
        server.createContext("/", new RootHandler()); //página inicial
        server.createContext("/api/tasks", new ApiTasksHandler()); //API das tarefas
        server.setExecutor(null);
        System.out.println("Rodando em http://localhost:" + PORT);
        server.start();
    }

    //rota da página inicial
    static class RootHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) { send(ex, 405, ""); return; }
            byte[] body = INDEX_HTML.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, body.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(body); }
        }
    }

    //rota da API de tarefas
    static class ApiTasksHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            URI uri = ex.getRequestURI();
            String path = uri.getPath();

            try {
                //listar tarefas
                if ("GET".equals(method) && "/api/tasks".equals(path)) {
                    sendJson(ex, 200, listarJSON());
                    return;
                }
                //criar tarefa
                if ("POST".equals(method) && "/api/tasks".equals(path)) {
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String titulo = jsonGet(body, "titulo");
                    String descricao = jsonGet(body, "descricao");
                    //titulo obrigatório
                    if (titulo == null || titulo.isBlank()) {
                        sendJson(ex, 400, "{\"error\":\"titulo obrigatório\"}");
                        return;
                    }
                    Map<String, Object> t = criar(titulo, descricao == null ? "" : descricao);
                    salvar();
                    sendJson(ex, 200, toJsonTask(t));
                    return;
                }
                //alterar status
                if ("PATCH".equals(method) && path.startsWith("/api/tasks/") && path.endsWith("/status")) {
                    String id = path.substring("/api/tasks/".length(), path.length() - "/status".length());
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String stStr = jsonGet(body, "status");
                    if (stStr == null) { sendJson(ex, 400, "{\"error\":\"status ausente\"}"); return; }
                    int st = clampStatus(parseIntSafe(stStr, 0));
                    int i = findIdxById(id);
                    if (i < 0) { sendJson(ex, 404, "{\"error\":\"not found\"}"); return; }
                    status[i] = st;
                    salvar();
                    sendJson(ex, 200, toJsonTask(mapOf(i)));
                    return;
                }
                //deletar tarefa
                if ("DELETE".equals(method) && path.startsWith("/api/tasks/")) {
                    String id = path.substring("/api/tasks/".length());
                    int i = findIdxById(id);
                    if (i < 0) { sendJson(ex, 404, "{\"error\":\"not found\"}"); return; }
                    //remove e ajusta a lista
                    for (int k = i; k < n - 1; k++) {
                        ids[k] = ids[k+1]; titulos[k] = titulos[k+1]; descrs[k] = descrs[k+1];
                        status[k] = status[k+1]; criados[k] = criados[k+1];
                    }
                    n--;
                    salvar();
                    sendJson(ex, 204, "");
                    return;
                }
                //rota não encontrada
                send(ex, 404, "");
            } catch (Exception e) {
                e.printStackTrace();
                sendJson(ex, 500, "{\"error\":\"server\"}");
            }
        }
    }

    //HTML inicial com CSS e JS
    static final String INDEX_HTML = """ ... """; 

    //carrega tarefas do CSV
    static void carregar() { ... }

    //salva tarefas no CSV
    static void salvar() { ... }

    //cria uma tarefa nova
    static Map<String, Object> criar(String titulo, String descr) { ... }

    //busca tarefa pelo id
    static int findIdxById(String id){ ... }

    //representa tarefa como mapa
    static Map<String,Object> mapOf(int i){ ... }

    //lista todas em JSON
    static String listarJSON(){ ... }

    //converte tarefa para JSON
    static String toJsonTask(Map<String,Object> t){ ... }

    //lê valor de um campo no JSON
    static String jsonGet(String body, String key){ ... }

    //funções auxiliares de string, JSON e números
    static String stripQuotes(String s){ ... }
    static void send(HttpExchange ex, int code, String body) throws IOException { ... }
    static void sendJson(HttpExchange ex, int code, String body) throws IOException { ... }
    static String esc(String s){ ... }
    static String[] splitCsv(String line){ ... }
    static String jsonEsc(String s){ ... }
    static int clampStatus(int s){ ... }
    static int parseIntSafe(String s, int def){ ... }
    static long parseLongSafe(String s, long def){ ... }
}
