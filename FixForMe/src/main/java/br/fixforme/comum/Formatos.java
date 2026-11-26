package br.fixforme.comum;

import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Pequenas funções de texto/data usadas por várias regras. A tela recebe tudo já formatado. */
public final class Formatos {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DIA_MES_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private Formatos() {}

    public static String data(LocalDateTime t) { return t.format(DATA); }
    public static String data(LocalDate d) { return d.format(DATA); }
    public static String diaMes(LocalDateTime t) { return t.format(DIA_MES); }
    public static String diaMesHora(LocalDateTime t) { return t.format(DIA_MES_HORA); }

    /** "há 20 min", "há 2 h", "ontem", "há 3 dias". */
    public static String relativo(LocalDateTime t) {
        long min = Duration.between(t, LocalDateTime.now()).toMinutes();
        if (min < 1) return "agora";
        if (min < 60) return "há " + min + " min";
        long horas = min / 60;
        if (horas < 24) return "há " + horas + " h";
        long dias = horas / 24;
        return dias == 1 ? "ontem" : "há " + dias + " dias";
    }

    /** Foto provisória: iniciais do primeiro e do último nome. "Lucas Machado" -> "LM". */
    public static String iniciais(String nome) {
        String[] partes = nome.trim().split("\\s+");
        String primeira = partes[0].substring(0, 1);
        String ultima = partes.length > 1 ? partes[partes.length - 1].substring(0, 1) : "";
        return (primeira + ultima).toUpperCase();
    }

    /** Minúsculas e sem acento, para comparar textos ("Maringá" == "maringa"). */
    public static String normalizar(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

    /** O pedido só tem a descrição; o "título" da lista é a primeira frase, cortada em 45 letras. */
    public static String titulo(String descricao) {
        String d = descricao.strip().replaceAll("\\s+", " ");
        int fim = d.length();
        for (char c : new char[] {'.', '!', '?'}) {
            int i = d.indexOf(c);
            if (i > 0 && i < fim) fim = i;
        }
        d = d.substring(0, fim);
        if (d.length() <= 45) return d;
        int espaco = d.lastIndexOf(' ', 45);
        return d.substring(0, espaco > 20 ? espaco : 45) + "…";
    }

    /** Nota com uma casa decimal (4.4666 -> 4.5). */
    public static double umaCasa(double v) { return Math.round(v * 10) / 10.0; }

    public static boolean vazio(String s) { return s == null || s.isBlank(); }
}
