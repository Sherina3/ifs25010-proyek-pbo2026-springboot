package org.delcom.ifs25010springboot.config;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.ServletContext;
import java.nio.file.Path;
import java.util.UUID;
import org.delcom.ifs25010springboot.adapter.ai.OpenAiSoalService;
import org.delcom.ifs25010springboot.adapter.repository.JdbcGeoRepository;
import org.delcom.ifs25010springboot.adapter.storage.FileStorage;
import org.delcom.ifs25010springboot.domain.exception.DomainException;
import org.delcom.ifs25010springboot.domain.repository.IGeoAiService;
import org.delcom.ifs25010springboot.domain.repository.IGeoRepository;
import org.delcom.ifs25010springboot.support.InMemoryGeoRepository;
import org.delcom.ifs25010springboot.usecase.GeoUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

class AppConfigTest {
    private final AppConfig config = new AppConfig();
    @TempDir Path temporary;

    @Test void membuatBeanRepositoryDanLayananAi() {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:cfg_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        IGeoRepository repo = config.geoRepository(new JdbcTemplate(ds));
        assertInstanceOf(JdbcGeoRepository.class, repo);

        IGeoAiService ai = config.geoAi("", "", "");
        assertInstanceOf(OpenAiSoalService.class, ai);
        assertThrows(DomainException.class, () -> ai.buatSoal("buat soal"));
    }

    @Test void membuatUseCaseDanFileStorage() {
        GeoUseCase useCase = config.geoUseCase(new InMemoryGeoRepository(), prompt -> java.util.List.of());
        assertNotNull(useCase);

        FileStorage storage = config.fileStorage(temporary.toString());
        assertEquals(temporary.toAbsolutePath().normalize(), storage.getRootDir());
    }

    @Test void runnerMembuatAdminSekaliSaja() throws Exception {
        var repo = new InMemoryGeoRepository();
        GeoUseCase useCase = config.geoUseCase(repo, prompt -> java.util.List.of());
        ApplicationRunner runner = config.buatAdmin(useCase, "root", "password-root");

        runner.run(null);
        runner.run(null);

        assertEquals(1, repo.users.size());
        assertTrue(repo.users.get("root").admin());
    }

    @Test void mendaftarkanFolderUploadSebagaiResourceHandler() {
        FileStorage storage = config.fileStorage(temporary.toString());
        WebMvcConfigurer configurer = config.uploads(storage);
        var registry = new ResourceHandlerRegistry(new GenericApplicationContext(), (ServletContext) null);

        configurer.addResourceHandlers(registry);

        assertTrue(registry.hasMappingForPattern("/uploads/**"));
    }
}
