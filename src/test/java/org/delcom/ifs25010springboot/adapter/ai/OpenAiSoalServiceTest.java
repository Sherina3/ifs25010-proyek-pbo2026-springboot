package org.delcom.ifs25010springboot.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import org.delcom.ifs25010springboot.domain.entity.AiSoal;
import org.delcom.ifs25010springboot.domain.exception.DomainException;
import org.delcom.ifs25010springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class OpenAiSoalServiceTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String SOAL_JSON = "[{\"pertanyaan\":\"Volume kubus sisi 3 cm?\",\"opsiA\":\"9\","
            + "\"opsiB\":\"18\",\"opsiC\":\"27\",\"opsiD\":\"81\",\"jawaban\":\"c\"}]";

    interface Responder {
        HttpResponse<String> kirim(HttpRequest request) throws IOException, InterruptedException;
    }

    /** HttpClient palsu agar tes tidak memerlukan jaringan. */
    static final class FakeClient extends HttpClient {
        private final Responder responder;
        HttpRequest terakhir;

        FakeClient(Responder responder) { this.responder = responder; }

        @Override public Optional<CookieHandler> cookieHandler() { return Optional.empty(); }
        @Override public Optional<Duration> connectTimeout() { return Optional.empty(); }
        @Override public Redirect followRedirects() { return Redirect.NEVER; }
        @Override public Optional<ProxySelector> proxy() { return Optional.empty(); }
        @Override public SSLContext sslContext() {
            try { return SSLContext.getDefault(); } catch (java.security.NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
        }
        @Override public SSLParameters sslParameters() { return new SSLParameters(); }
        @Override public Optional<Authenticator> authenticator() { return Optional.empty(); }
        @Override public Version version() { return Version.HTTP_1_1; }
        @Override public Optional<Executor> executor() { return Optional.empty(); }

        @Override @SuppressWarnings("unchecked")
        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler)
                throws IOException, InterruptedException {
            terakhir = request;
            return (HttpResponse<T>) responder.kirim(request);
        }

        @Override public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                HttpResponse.BodyHandler<T> handler) { throw new UnsupportedOperationException(); }

        @Override public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                HttpResponse.BodyHandler<T> handler, HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
            throw new UnsupportedOperationException();
        }
    }

    record FakeResponse(int status, String isi) implements HttpResponse<String> {
        @Override public int statusCode() { return status; }
        @Override public HttpRequest request() { return null; }
        @Override public Optional<HttpResponse<String>> previousResponse() { return Optional.empty(); }
        @Override public HttpHeaders headers() { return HttpHeaders.of(Map.of(), (a, b) -> true); }
        @Override public String body() { return isi; }
        @Override public Optional<SSLSession> sslSession() { return Optional.empty(); }
        @Override public URI uri() { return URI.create("https://api.example.com"); }
        @Override public HttpClient.Version version() { return HttpClient.Version.HTTP_1_1; }
    }

    private static String balasan(String isi) {
        return JSON.writeValueAsString(Map.of("choices", List.of(Map.of("message", Map.of("content", isi)))));
    }

    private static OpenAiSoalService layanan(Responder responder) {
        return new OpenAiSoalService(" https://api.example.com/v1 ", " kunci ", " model-uji ", new FakeClient(responder));
    }

    @Test void membuatSoalDariRespons() {
        FakeClient client = new FakeClient(r -> new FakeResponse(200, balasan("Berikut soalnya:\n" + SOAL_JSON + "\nSelesai.")));
        var service = new OpenAiSoalService(" https://api.example.com/v1 ", " kunci ", " model-uji ", client);

        List<AiSoal> hasil = service.buatSoal("  Buat soal kubus  ");

        assertEquals(1, hasil.size());
        assertEquals("Volume kubus sisi 3 cm?", hasil.getFirst().pertanyaan());
        assertEquals("C", hasil.getFirst().jawaban());
        assertEquals(URI.create("https://api.example.com/v1/chat/completions"), client.terakhir.uri());
        assertEquals("Bearer kunci", client.terakhir.headers().firstValue("Authorization").orElseThrow());
        assertEquals("application/json", client.terakhir.headers().firstValue("Content-Type").orElseThrow());
        assertTrue(client.terakhir.bodyPublisher().orElseThrow().contentLength() > 0);
    }

    @Test void menolakPromptKosong() {
        var service = layanan(r -> new FakeResponse(200, balasan(SOAL_JSON)));
        assertThrows(ValidationException.class, () -> service.buatSoal(null));
        assertThrows(ValidationException.class, () -> service.buatSoal("   "));
    }

    @Test void menolakKonfigurasiYangBelumLengkap() {
        for (var service : List.of(
                new OpenAiSoalService(null, "k", "m", new FakeClient(r -> null)),
                new OpenAiSoalService("e", " ", "m", new FakeClient(r -> null)),
                new OpenAiSoalService("e", null, "m", new FakeClient(r -> null)),
                new OpenAiSoalService("e", "k", null, new FakeClient(r -> null)),
                new OpenAiSoalService("", "", ""))) {
            DomainException ex = assertThrows(DomainException.class, () -> service.buatSoal("soal"));
            assertTrue(ex.getMessage().contains("OPENAI_ENDPOINT"));
        }
    }

    @Test void menolakStatusHttpDiLuarRentang2xx() {
        var gagalServer = layanan(r -> new FakeResponse(500, "error"));
        var terlaluAwal = layanan(r -> new FakeResponse(199, "info"));
        assertTrue(assertThrows(DomainException.class, () -> gagalServer.buatSoal("soal")).getMessage().contains("500"));
        assertTrue(assertThrows(DomainException.class, () -> terlaluAwal.buatSoal("soal")).getMessage().contains("199"));
    }

    @Test void gagalMenghubungiLayanan() {
        IOException sebab = new IOException("koneksi putus");
        var service = layanan(r -> { throw sebab; });
        DomainException ex = assertThrows(DomainException.class, () -> service.buatSoal("soal"));
        assertTrue(ex.getMessage().contains("koneksi putus"));
        assertSame(sebab, ex.getCause());
    }

    @Test void permintaanTerinterupsi() {
        var service = layanan(r -> { throw new InterruptedException("dihentikan"); });
        try {
            DomainException ex = assertThrows(DomainException.class, () -> service.buatSoal("soal"));
            assertTrue(ex.getMessage().contains("terinterupsi"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test void menolakResponsYangTidakValid() {
        assertTrue(assertThrows(DomainException.class,
                () -> layanan(r -> new FakeResponse(200, "{\"choices\":[]}")).buatSoal("soal")).getMessage().contains("JSON array"));
        assertTrue(assertThrows(DomainException.class,
                () -> layanan(r -> new FakeResponse(200, balasan("tidak ada larik"))).buatSoal("soal")).getMessage().contains("JSON array"));
        assertTrue(assertThrows(DomainException.class,
                () -> layanan(r -> new FakeResponse(200, balasan("[]"))).buatSoal("soal")).getMessage().contains("tidak berisi soal"));
        assertTrue(assertThrows(DomainException.class,
                () -> layanan(r -> new FakeResponse(200, balasan("[bukan json]"))).buatSoal("soal")).getMessage().contains("membaca respons JSON"));
        assertTrue(assertThrows(DomainException.class,
                () -> layanan(r -> new FakeResponse(200, "bukan json sama sekali")).buatSoal("soal")).getMessage().contains("membaca respons JSON"));
    }

    @Test void soalDenganFieldKosongDitolakOlehEntitas() {
        var service = layanan(r -> new FakeResponse(200, balasan("[{\"pertanyaan\":\"Q\"}]")));
        assertThrows(ValidationException.class, () -> service.buatSoal("soal"));
    }

    @Test void alamatSelaluBerakhirDiChatCompletions() {
        assertEquals("https://x/v1/chat/completions", OpenAiSoalService.alamat("https://x/v1"));
        assertEquals("https://x/v1/chat/completions", OpenAiSoalService.alamat("https://x/v1/"));
        assertEquals("https://x/v1/chat/completions", OpenAiSoalService.alamat("https://x/v1/chat/completions"));
        assertEquals("https://x/v1/chat/completions", OpenAiSoalService.alamat("https://x/v1/chat/completions/"));
    }

    @Test void ambilLarikMemotongTeksDiLuarKurung() {
        assertEquals("[1, 2]", OpenAiSoalService.ambilLarik("awal [1, 2] akhir"));
        assertThrows(DomainException.class, () -> OpenAiSoalService.ambilLarik("] terbalik ["));
        assertThrows(DomainException.class, () -> OpenAiSoalService.ambilLarik("tanpa kurung"));
    }
}
