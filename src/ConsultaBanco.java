import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class ConsultaBanco {
    public static void main(String[] args) throws IOException, InterruptedException {
        Scanner scanner = new Scanner (System.in);
        System.out.println("Digite o código do BAnco (3 Digitos, ex: 001, 104, 237): ");
        String codigoBanco = scanner.nextLine();
        scanner.close();


        // URL da API de Bancos (BrasilAPI)
        String url = "https://brasilapi.com.br/api/banks/v1/" + codigoBanco;


        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        System.out.println("\n COnsultando API (Catálogo de Bancos)...");
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            System.out.println("--- ENCONTRADO! (Status 200 OK) ---");


            String jsonResposta = response.body();

            // O JSON é plano : {"ispb": "...", "name": "...", ...}

            String nomeCurto = extrairValor(jsonResposta, "name");
            String nomeCompleto = extrairValor(jsonResposta, "fullName");
            String ispb = extrairValor(jsonResposta, "ispb");
            String code = extrairValor(jsonResposta, "code");

            // --- IMPRIMINDO A "FICHA" DP BANCO ---

            System.out.println("\n==== Ficha do Banco ====");
            System.out.println("Código (COMPE):" + code);
            System.out.println("Nome Fantasia: " + nomeCurto);
            System.out.println("Nome Completo: " + nomeCompleto);
            System.out.println("ISPB (Código nacional): " + ispb);
            System.out.println("=================================");
        } else if (response.statusCode() == 404) {
            System.out.println("--- ERRO 404: Banco não encontrado ---");
            System.out.println("Verifique se o código está correto.");
        } else {
            System.out.println("Falha ao consultar. código: " + response.statusCode());
        }
    }


    /**
     * ( O NOSSO PARSER ROBUSTO FINAL)
     * Procurar por uma chave JSON, extraí seu valor e aplica o . trim() para robuztez
     */
    private static String extrairValor(String json, String chave) {
        try {
            String chaveDeBuscaAspas = "\"" +  chave + "\":\"";
            String chaveDeBuscaNuemros = "\"" +  chave + "\":";

            int indiceInicioChave = json.indexOf(chaveDeBuscaAspas);
            boolean valorTemAspas = true;

            if (indiceInicioChave == -1) {
                indiceInicioChave = json.indexOf(chaveDeBuscaNuemros);
                valorTemAspas = false;
                if (indiceInicioChave == -1) return "n/a (chave '" + chave + "' não encontrado)";
            }
            int indiceInicoValor = indiceInicioChave + (valorTemAspas ? chaveDeBuscaAspas.length() :  chaveDeBuscaNuemros.length());

            int indiceFimValor;
            if (valorTemAspas) {
                indiceFimValor = json.indexOf("\"", indiceInicoValor);
            } else {
                // Para número e booleanos, o valor termina em ',' ou '}'
                indiceFimValor = json.indexOf(",", indiceInicoValor);
                if (indiceFimValor == -1) {
                    indiceFimValor = json.indexOf("}", indiceInicoValor);
                }
            }


            String valor = json.substring(indiceInicoValor, indiceFimValor);
            return valor.trim(); // O .trim( grarante que funciona com JSON formatado!
        } catch (Exception e) {
            return "n/a (erro no parse; " + e.getMessage() + ")";
        }
    }
}