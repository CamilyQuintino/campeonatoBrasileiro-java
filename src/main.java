//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class main {


    static class Time {
        String nome;
        int pontos = 0;
        int vitorias = 0;
        int empates = 0;
        int derrotas = 0;
        int golsPro = 0;
        int golsContra = 0;

        public Time(String nome) {
            this.nome = nome;
        }

        public int getSaldoGols() {
            return golsPro - golsContra;
        }
    }

    public static String[] parsearPartida(String linha) {
        try {
            String[] partes = linha.split(":");

            if (partes.length != 4) {
                throw new Exception();
            }

            String timeCasa = partes[0].trim().toUpperCase();
            int golsCasa = Integer.parseInt(partes[1].trim());
            int golsFora = Integer.parseInt(partes[2].trim());
            String timeFora = partes[3].trim().toUpperCase();

            return new String[]{
                    timeCasa,
                    String.valueOf(golsCasa),
                    String.valueOf(golsFora),
                    timeFora
            };

        } catch (Exception e) {
            System.out.println("[ERRO] Linha inválida: " + linha);
            return null;
        }
    }


    public static String getCategoria(int pontos) {
        switch (pontos) {
            case 20,21,22,23,24,25 -> { return "LIDER"; }
            case 14,15,16,17,18,19 -> { return "G4"; }
            case 8,9,10,11,12,13 -> { return "MEIO DE TABELA"; }
            case 4,5,6,7 -> { return "ALERTA"; }
            default -> { return "REBAIXAMENTO"; }
        }
    }

    public static void main(String[] args) {

        String[] partidas = {
                "Flamengo:3:1:Palmeiras",
                "Corinthians:0:0:São Paulo",
                "Atletico-MG:2:2:Fluminense",
                "Palmeiras:1:0:Corinthians",
                "São Paulo:3:2:Flamengo",
                "Fluminense:0:1:Atletico-MG",
                "Flamengo:2:0:Corinthians",
                "Palmeiras:4:1:Fluminense",
                "São Paulo:0:0:Atletico-MG",
                "Corinthians:1:3:Fluminense",
                "Atletico-MG:0:2:Flamengo",
                "Fluminense:1:1:São Paulo"
        };

        Map<String, Time> tabela = new HashMap<>();


        for (String linha : partidas) {

            String[] dados = parsearPartida(linha);
            if (dados == null) continue;

            String casa = dados[0];
            int golsCasa = Integer.parseInt(dados[1]);
            int golsFora = Integer.parseInt(dados[2]);
            String fora = dados[3];

            tabela.putIfAbsent(casa, new Time(casa));
            tabela.putIfAbsent(fora, new Time(fora));

            Time tCasa = tabela.get(casa);
            Time tFora = tabela.get(fora);


            tCasa.golsPro += golsCasa;
            tCasa.golsContra += golsFora;

            tFora.golsPro += golsFora;
            tFora.golsContra += golsCasa;


            if (golsCasa > golsFora) {
                tCasa.pontos += 3;
                tCasa.vitorias++;
                tFora.derrotas++;
            } else if (golsCasa < golsFora) {
                tFora.pontos += 3;
                tFora.vitorias++;
                tCasa.derrotas++;
            } else {
                tCasa.pontos++;
                tFora.pontos++;
                tCasa.empates++;
                tFora.empates++;
            }
        }




        tabela.values().stream()
                .max(Comparator.comparingInt(t -> t.golsPro))
                .ifPresent(t -> System.out.println("Mais gols: " + t.nome));


        double media = tabela.values().stream()
                .mapToInt(t -> t.golsPro)
                .average()
                .orElse(0);

        System.out.println("Média de gols: " + media);


        List<Time> rebaixados = tabela.values().stream()
                .filter(t -> t.pontos < 4)
                .toList();

        System.out.println("Rebaixados:");
        rebaixados.forEach(t -> System.out.println(t.nome));


        List<Time> ordenados = tabela.values().stream()
                .sorted((a, b) -> {
                    if (b.pontos != a.pontos) return b.pontos - a.pontos;
                    return b.getSaldoGols() - a.getSaldoGols();
                })
                .toList();


        System.out.println("\n=== CAMPEONATO BRASILEIRO 2026 ===");
        System.out.println("POS | TIME         | PTS | V | E | D | SG | CATEGORIA");

        int pos = 1;

        for (Time t : ordenados) {
            System.out.printf("%2d  | %-12s | %3d | %2d | %2d | %2d | %+3d | %s\n",
                    pos++,
                    t.nome,
                    t.pontos,
                    t.vitorias,
                    t.empates,
                    t.derrotas,
                    t.getSaldoGols(),
                    getCategoria(t.pontos)
            );
        }
    }
}