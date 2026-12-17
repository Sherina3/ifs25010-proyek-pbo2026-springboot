package org.delcom.ifs25010springboot;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AppTest {
    @Test void mainMenjalankanAplikasiDenganDatabaseH2() {
        assertDoesNotThrow(() -> App.main(new String[] {
                "--spring.main.web-application-type=none",
                "--spring.main.banner-mode=off",
                // Konfigurasi Vaadin memerlukan konteks web penuh dan frontend; tidak relevan untuk tes ini.
                "--spring.autoconfigure.exclude=com.vaadin.flow.spring.SpringBootAutoConfiguration,"
                        + "com.vaadin.flow.spring.SpringSecurityAutoConfiguration,"
                        + "com.vaadin.flow.spring.VaadinApplicationConfiguration,"
                        + "com.vaadin.flow.spring.VaadinScopesConfig,"
                        + "com.vaadin.flow.spring.VaadinServletConfiguration",
                "--spring.datasource.url=jdbc:h2:mem:app_main_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--app.root-password=admin12345",
                "--app.upload-dir=target/test-uploads-app"
        }));
    }

    @Test void kelasAppDapatDibuat() {
        assertNotNull(new App());
    }
}
