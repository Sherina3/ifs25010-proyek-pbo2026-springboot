package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.HttpStatusCode;

/** Halaman 404 kustom: punya judul, landmark main, dan heading level-1 (lolos Axe). */
@PageTitle("Halaman Tidak Ditemukan | GeoLab")
public class HalamanTidakDitemukanView extends VerticalLayout implements HasErrorParameter<NotFoundException> {
    public HalamanTidakDitemukanView() {
        addClassName("geo-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        var judul = new H1("Halaman tidak ditemukan");
        judul.addClassName("geo-judul");
        var info = new Paragraph("Alamat yang kamu buka tidak tersedia di GeoLab.");
        info.addClassName("geo-sub");
        var kartu = new VerticalLayout(judul, info, new RouterLink("Kembali ke beranda", MainView.class));
        kartu.addClassName("geo-auth-card");
        kartu.setWidthFull();
        kartu.setMaxWidth("420px");
        kartu.setAlignItems(Alignment.CENTER);
        add(kartu);
    }

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<NotFoundException> parameter) {
        return HttpStatusCode.NOT_FOUND.getCode();
    }
}
