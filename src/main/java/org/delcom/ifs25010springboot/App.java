package org.delcom.ifs25010springboot;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Theme(value = "geolab", variant = Lumo.LIGHT)
public class App implements AppShellConfigurator {
    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addMetaTag("description",
                "GeoLab: aplikasi belajar bangun ruang dengan materi, kalkulator volume, dan kuis interaktif.");
        settings.addFavIcon("icon", "favicon.ico", "32x32");
    }

    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(App.class, args);
    }
}