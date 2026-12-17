package org.delcom.ifs25010springboot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.*;
import org.delcom.ifs25010springboot.adapter.ai.OpenAiSoalService;
import org.delcom.ifs25010springboot.adapter.repository.JdbcGeoRepository;
import org.delcom.ifs25010springboot.adapter.security.BcryptHasher;
import org.delcom.ifs25010springboot.adapter.storage.FileStorage;
import org.delcom.ifs25010springboot.domain.repository.*;
import org.delcom.ifs25010springboot.usecase.GeoUseCase;

@Configuration
public class AppConfig {
    @Bean
    IGeoRepository geoRepository(JdbcTemplate db) { return new JdbcGeoRepository(db); }

    @Bean
    IGeoAiService geoAi(@Value("${app.openai.endpoint:}") String endpoint,
            @Value("${app.openai.key:}") String key, @Value("${app.openai.model:}") String model) {
        return new OpenAiSoalService(endpoint, key, model);
    }

    @Bean
    GeoUseCase geoUseCase(IGeoRepository repo, IGeoAiService ai) {
        return new GeoUseCase(repo, new BcryptHasher(), ai);
    }

    @Bean
    FileStorage fileStorage(@Value("${app.upload-dir:uploads}") String dir) { return new FileStorage(dir); }

    @Bean
    ApplicationRunner buatAdmin(GeoUseCase geo, @Value("${app.root-username}") String user,
            @Value("${app.root-password}") String pass) {
        return args -> geo.buatAdmin(user, pass);
    }

    @Bean
    WebMvcConfigurer uploads(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations(storage.getRootDir().toUri().toString());
            }
        };
    }
}
