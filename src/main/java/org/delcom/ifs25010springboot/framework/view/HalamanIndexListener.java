package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import com.vaadin.flow.server.communication.IndexHtmlResponse;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

/**
 * Memperbaiki dokumen awal (index.html) sebelum dikirim ke browser, supaya pemeriksa
 * otomatis (Lighthouse/Axe) sudah melihat judul, bahasa, dan landmark sejak awal pemuatan.
 */
@Component
public class HalamanIndexListener implements VaadinServiceInitListener {
    static final String JUDUL_AWAL = "GeoLab - Belajar Bangun Ruang";

    /** Indikator koneksi bawaan Vaadin berada di luar landmark; jadikan region bernama. */
    static final String SKRIP_INDIKATOR = """
            (function () {
              function perbaiki() {
                var el = document.querySelector('vaadin-connection-indicator');
                if (!el) { return false; }
                el.setAttribute('role', 'region');
                el.setAttribute('aria-label', 'Status koneksi');
                return true;
              }
              if (!perbaiki()) {
                var pengamat = new MutationObserver(function () {
                  if (perbaiki()) { pengamat.disconnect(); }
                });
                pengamat.observe(document.documentElement, { childList: true, subtree: true });
              }
            })();
            """;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(this::ubah);
    }

    private void ubah(IndexHtmlResponse respons) {
        Document dokumen = respons.getDocument();
        dokumen.title(JUDUL_AWAL);
        dokumen.select("html").attr("lang", "id");
        dokumen.head().appendElement("script").appendChild(new DataNode(SKRIP_INDIKATOR));
    }
}
