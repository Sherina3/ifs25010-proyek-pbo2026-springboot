package org.delcom.ifs25010springboot.adapter.ai;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.delcom.ifs25010springboot.domain.entity.AiSoal;
import org.delcom.ifs25010springboot.domain.exception.*;
import org.delcom.ifs25010springboot.domain.repository.IGeoAiService;

public class OpenAiSoalService implements IGeoAiService {
    private static final String SYSTEM_PROMPT = """
            Anda adalah guru matematika. Buat soal pilihan ganda tentang bangun ruang dari permintaan pengguna.
            Balas HANYA JSON array murni tanpa penjelasan. Setiap objek wajib punya field:
            "pertanyaan", "opsiA", "opsiB", "opsiC", "opsiD" (string), dan "jawaban" (salah satu "A","B","C","D").
            Contoh: [{"pertanyaan":"Volume kubus sisi 3 cm?","opsiA":"9","opsiB":"18","opsiC":"27","opsiD":"81","jawaban":"C"}]
            """;
    private static final String KUNCI_CONTENT = "content";
    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;
    private final JsonMapper json = JsonMapper.builder().build();

    public OpenAiSoalService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build());
    }

    public OpenAiSoalService(String endpoint, String apiKey, String model, HttpClient httpClient) {
        this.endpoint = endpoint == null ? "" : endpoint.trim();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null ? "" : model.trim();
        this.httpClient = httpClient;
    }

    @Override
    public List<AiSoal> buatSoal(String prompt) {
        if (prompt == null || prompt.isBlank()) throw new ValidationException("Prompt AI tidak boleh kosong.");
        if (endpoint.isEmpty() || apiKey.isEmpty() || model.isEmpty())
            throw new DomainException("Konfigurasi OPENAI_ENDPOINT, OPENAI_KEY, atau OPENAI_MODEL belum lengkap.");
        ObjectNode root = json.createObjectNode();
        root.put("model", model);
        root.put("temperature", 0.3);
        ArrayNode pesan = root.putArray("messages");
        pesan.addObject().put("role", "system").put(KUNCI_CONTENT, SYSTEM_PROMPT);
        pesan.addObject().put("role", "user").put(KUNCI_CONTENT, prompt.trim());
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(alamat(endpoint)))
                .timeout(Duration.ofSeconds(60)).header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(root))).build();
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI terinterupsi.", ex);
        } catch (IOException ex) {
            throw new DomainException("Gagal menghubungi layanan AI: " + ex.getMessage(), ex);
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new DomainException("Layanan AI mengembalikan status HTTP " + response.statusCode());
        return baca(response.body());
    }

    private List<AiSoal> baca(String body) {
        try {
            String isi = json.readTree(body).path("choices").path(0).path("message").path(KUNCI_CONTENT).asString("");
            JsonNode larik = json.readTree(ambilLarik(isi));
            if (larik.isEmpty()) throw new DomainException("Respons AI tidak berisi soal.");
            List<AiSoal> hasil = new ArrayList<>();
            for (JsonNode n : larik) {
                hasil.add(new AiSoal(teks(n, "pertanyaan"), teks(n, "opsiA"), teks(n, "opsiB"),
                        teks(n, "opsiC"), teks(n, "opsiD"), teks(n, "jawaban").toUpperCase(Locale.ROOT)));
            }
            return hasil;
        } catch (JacksonException ex) {
            throw new DomainException("Gagal membaca respons JSON dari AI.", ex);
        }
    }

    private static String teks(JsonNode n, String kunci) { return n.path(kunci).asString("").trim(); }

    static String alamat(String dasar) {
        String c = dasar.endsWith("/") ? dasar.substring(0, dasar.length() - 1) : dasar;
        return c.endsWith("/chat/completions") ? c : c + "/chat/completions";
    }

    static String ambilLarik(String isi) {
        int awal = isi.indexOf('[');
        int akhir = isi.lastIndexOf(']');
        if (awal < 0 || akhir < awal) throw new DomainException("Respons AI tidak memuat JSON array yang valid.");
        return isi.substring(awal, akhir + 1);
    }
}
