package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25010springboot.usecase.GeoUseCase;

@Route("login")
@PageTitle("Masuk | GeoLab")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    public LoginView(GeoUseCase geo) {
        addClassName("geo-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        var nama = new TextField("Username");
        nama.setPlaceholder("Masukkan username");
        nama.setWidthFull();
        nama.setId("login-username");
        nama.getElement().setAttribute("name", "username");
        nama.setAutocomplete(com.vaadin.flow.component.textfield.Autocomplete.USERNAME);

        var pass = new PasswordField("Password");
        pass.setPlaceholder("Masukkan password");
        pass.setWidthFull();
        pass.setId("login-password");
        pass.getElement().setAttribute("name", "password");
        pass.setAutocomplete(com.vaadin.flow.component.textfield.Autocomplete.CURRENT_PASSWORD);

        var masuk = new Button("Masuk", e -> Aksi.jalan(() -> {
            Aksi.set(geo.masuk(nama.getValue(), pass.getValue()));
            // full page load: session sudah tersimpan, dan skrip login otomatis bisa mendeteksi navigasi
            UI.getCurrent().getPage().setLocation("/");
        }));
        masuk.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        masuk.addClassName("geo-auth-submit");
        masuk.setWidthFull();
        masuk.setId("login-submit");
        masuk.getElement().setAttribute("type", "submit");
        masuk.addClickShortcut(Key.ENTER);

        var judul = new H1("GeoLab");
        judul.addClassName("geo-judul");
        var sub = new Paragraph("Jelajahi bangun ruang dengan seru");
        sub.addClassName("geo-sub");
        var ajakan = new Paragraph("Masuk untuk melanjutkan pembelajaran");
        ajakan.addClassName("geo-auth-hint");

        var kartu = new VerticalLayout(Tema.logo(), judul, sub, ajakan, nama, pass, masuk,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        kartu.addClassName("geo-auth-card");
        kartu.setWidthFull();
        kartu.setMaxWidth("420px");
        kartu.setAlignItems(Alignment.CENTER);
        kartu.setPadding(true);
        kartu.setSpacing(true);
        add(kartu);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (Aksi.user() != null) event.forwardTo("");
    }
}