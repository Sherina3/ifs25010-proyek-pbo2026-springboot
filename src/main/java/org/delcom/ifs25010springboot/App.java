package org.delcom.ifs25010springboot;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Theme(value = "geolab", variant = Lumo.LIGHT)
@Meta(name = "description",
        content = "GeoLab: aplikasi belajar bangun ruang dengan materi, kalkulator volume, dan kuis interaktif.")
public class App implements AppShellConfigurator {
    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(App.class, args);
    }
}