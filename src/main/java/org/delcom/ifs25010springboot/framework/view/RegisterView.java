package org.delcom.ifs25010springboot.framework.view;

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

@Route("register")
@PageTitle("Daftar Akun | GeoLab")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    public RegisterView(GeoUseCase geo) {
        addClassName("geo-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        var nama = new TextField("Username");
        nama.setPlaceholder("Buat username");
        nama.setWidthFull();
        var lengkap = new TextField("Nama lengkap");
        lengkap.setPlaceholder("Masukkan nama lengkap");
        lengkap.setWidthFull();
        var pass = new PasswordField("Password (minimal 8 karakter)");
        pass.setPlaceholder("Buat password");
        pass.setWidthFull();

        var daftar = new Button("Buat akun", e -> Aksi.jalan(() -> {
            geo.daftar(nama.getValue(), lengkap.getValue(), pass.getValue());
            UI.getCurrent().navigate("login");
        }));
        daftar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        daftar.addClassName("geo-auth-submit");
        daftar.setWidthFull();

        var judul = new H1("Buat Akun GeoLab");
        judul.addClassName("geo-judul");
        var sub = new Paragraph("Mulai belajar bangun ruang dengan akunmu");
        sub.addClassName("geo-sub");
        var kartu = new VerticalLayout(Tema.logo(), judul, sub, nama, lengkap, pass, daftar,
                new RouterLink("Sudah punya akun? Masuk", LoginView.class));
        kartu.addClassName("geo-auth-card");
        kartu.setWidthFull();
        kartu.setMaxWidth("440px");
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
