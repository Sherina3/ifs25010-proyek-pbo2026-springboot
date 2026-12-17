package org.delcom.ifs25010springboot;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {
    private static final List<String> KUNCI = List.of("DOTENV_TEST_A", "DOTENV_TEST_B", "DOTENV_TEST_C",
            "DOTENV_TEST_D", "DOTENV_TEST_E", "DOTENV_TEST_F", "DOTENV_TEST_G", "DOTENV_TEST_H", "DOTENV_TEST_I");

    @TempDir Path temporary;

    @AfterEach void bersihkan() {
        KUNCI.forEach(System::clearProperty);
    }

    @Test void membacaBerkasEnvDanMengabaikanBarisTidakValid() throws IOException {
        Path env = temporary.resolve(".env");
        Files.writeString(env, String.join("\n",
                "# komentar",
                "",
                "   ",
                "tanpa-tanda-sama",
                "=nilai-tanpa-kunci",
                "DOTENV_TEST_A=polos",
                "  DOTENV_TEST_B = \"dalam kutip ganda\" ",
                "DOTENV_TEST_C='dalam kutip tunggal'",
                "DOTENV_TEST_D=\"kutip tidak lengkap",
                "DOTENV_TEST_E='kutip tunggal tidak lengkap",
                "DOTENV_TEST_F=x",
                "DOTENV_TEST_G=a=b=c",
                "DOTENV_TEST_H=",
                ""));

        DotEnv.load(env);

        assertEquals("polos", System.getProperty("DOTENV_TEST_A"));
        assertEquals("dalam kutip ganda", System.getProperty("DOTENV_TEST_B"));
        assertEquals("dalam kutip tunggal", System.getProperty("DOTENV_TEST_C"));
        assertEquals("\"kutip tidak lengkap", System.getProperty("DOTENV_TEST_D"));
        assertEquals("'kutip tunggal tidak lengkap", System.getProperty("DOTENV_TEST_E"));
        assertEquals("x", System.getProperty("DOTENV_TEST_F"));
        assertEquals("a=b=c", System.getProperty("DOTENV_TEST_G"));
        assertEquals("", System.getProperty("DOTENV_TEST_H"));
        assertNull(System.getProperty("tanpa-tanda-sama"));
    }

    @Test void tidakMenimpaProperertiDanVariabelLingkunganYangSudahAda() throws IOException {
        String kunciEnv = System.getenv().keySet().stream()
                .filter(k -> !k.isEmpty() && k.indexOf('=') < 0).findFirst().orElseThrow();
        String nilaiEnv = System.getenv(kunciEnv);
        System.setProperty("DOTENV_TEST_I", "dari-jvm");
        Path env = temporary.resolve(".env");
        Files.writeString(env, "DOTENV_TEST_I=dari-berkas\n" + kunciEnv + "=ditimpa\n");

        DotEnv.load(env);

        assertEquals("dari-jvm", System.getProperty("DOTENV_TEST_I"));
        assertNotEquals("ditimpa", System.getProperty(kunciEnv));
        assertEquals(nilaiEnv, System.getenv(kunciEnv));
    }

    @Test void mengabaikanPathNullBerkasTidakAdaDanDirektori() {
        assertDoesNotThrow(() -> DotEnv.load((Path) null));
        assertDoesNotThrow(() -> DotEnv.load(temporary.resolve("tidak-ada.env")));
        assertDoesNotThrow(() -> DotEnv.load(temporary));
    }

    @Test void loadTanpaArgumenMembacaBerkasDiDirektoriKerja() {
        assertDoesNotThrow((org.junit.jupiter.api.function.Executable) DotEnv::load);
    }

    @Test void berkasDenganEncodingRusakMenjadiUncheckedIOException() throws IOException {
        Path env = temporary.resolve("rusak.env");
        Files.write(env, new byte[] {(byte) 0xC3, (byte) 0x28, '\n'});
        UncheckedIOException ex = assertThrows(UncheckedIOException.class, () -> DotEnv.load(env));
        assertTrue(ex.getMessage().contains("rusak.env"));
    }
}
