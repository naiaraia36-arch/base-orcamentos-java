package orcamentador;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Ponto de entrada da interface web local. O programa de terminal continua separado. */
public class OrcamentoWeb {
    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/api/calcular", OrcamentoWeb::calcular);
        server.createContext("/vendor/jspdf.umd.min.js", ex ->
            servirJavascript(ex, "/vendor/jspdf.umd.min.js", "web/vendor/jspdf.umd.min.js"));
        server.createContext("/vendor/fontes-pdf.js", ex ->
            servirJavascript(ex, "/vendor/fontes-pdf.js", "web/vendor/fontes-pdf.js"));
        server.createContext("/proposta-pdf.js", ex ->
            servirJavascript(ex, "/proposta-pdf.js", "web/proposta-pdf.js"));
        server.createContext("/", ex -> {
            String path = ex.getRequestURI().getPath();
            if (!path.equals("/") || !ex.getRequestMethod().equals("GET")) {
                responder(ex, 404, "text/plain", "Não encontrado");
                return;
            }
            responder(ex, 200, "text/html", Files.readString(Path.of("web/index.html")));
        });
        server.start();
        System.out.println("Orçamentador aberto em http://127.0.0.1:" + port);
    }

    private static void servirJavascript(HttpExchange ex, String rota, String arquivo) throws IOException {
        if (!ex.getRequestMethod().equals("GET") || !ex.getRequestURI().getPath().equals(rota)) {
            responder(ex, 404, "text/plain", "Não encontrado");
            return;
        }
        responder(ex, 200, "text/javascript", Files.readString(Path.of(arquivo)));
    }

    private static void calcular(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) {
            responder(ex, 405, "application/json", "{}");
            return;
        }
        try {
            byte[] body = ex.getRequestBody().readNBytes(65537);
            if (body.length > 65536) throw new IllegalArgumentException();
            Map<String, String> campos = new HashMap<>();
            for (String parte : new String(body, StandardCharsets.UTF_8).split("&")) {
                String[] par = parte.split("=", 2);
                if (par.length == 2) campos.put(par[0], URLDecoder.decode(par[1], StandardCharsets.UTF_8));
            }
            int dias = inteiro(campos, "dias", 0, 1000);
            int horas = inteiro(campos, "horas", 0, 24);
            double taxa = preco(campos, "taxa");
            int linhas = inteiro(campos, "linhas", 1, 100);
            var orcamento = new Orcamento(new ArrayList<>(), new MaoDeObra(horas, 0, dias, taxa));
            for (int i = 0; i < linhas; i++) {
                String nome = campos.getOrDefault("nome" + i, "");
                int qtd = inteiro(campos, "qtd" + i, 1, 10000);
                double unitario = preco(campos, "preco" + i);
                orcamento.adicionarItem(new Produto(nome, campos.getOrDefault("loja" + i, ""), unitario), qtd);
            }
            var materiais = BigDecimal.ZERO.setScale(2);
            var subtotais = new ArrayList<String>();
            for (var item : orcamento.getItens()) {
                var subtotal = dinheiro(item.subTotal());
                subtotais.add(subtotal.toPlainString());
                materiais = materiais.add(subtotal);
            }
            var maoDeObra = dinheiro(orcamento.getMaoDeObra().calcularCustoTotal());
            String json = "{\"materiais\":" + materiais.toPlainString() + ",\"maoDeObra\":"
                + maoDeObra.toPlainString() + ",\"total\":" + materiais.add(maoDeObra).toPlainString()
                + ",\"horas\":" + dias * horas + ",\"subtotais\":[" + String.join(",", subtotais) + "]}";
            responder(ex, 200, "application/json", json);
        } catch (IllegalArgumentException erro) {
            responder(ex, 400, "application/json", "{\"erro\":\"Confira as quantidades e os valores preenchidos.\"}");
        }
    }

    private static int inteiro(Map<String,String> campos, String nome, int min, int max) {
        int valor = Integer.parseInt(campos.getOrDefault(nome, "0"));
        if (valor < min || valor > max) throw new IllegalArgumentException();
        return valor;
    }

    private static double preco(Map<String,String> campos, String nome) {
        String valor = campos.getOrDefault(nome, "0").strip().replace(',', '.');
        if (valor.isEmpty()) return 0;
        if (!valor.matches("[0-9]{1,6}(\\.[0-9]{1,2})?")) throw new IllegalArgumentException();
        return Double.parseDouble(valor);
    }

    private static BigDecimal dinheiro(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }

    private static void responder(HttpExchange ex, int status, String tipo, String corpo) throws IOException {
        try (ex) {
            var bytes = corpo.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
            ex.getResponseHeaders().set("Cache-Control", "no-store");
            ex.sendResponseHeaders(status, bytes.length);
            ex.getResponseBody().write(bytes);
        }
    }
}
