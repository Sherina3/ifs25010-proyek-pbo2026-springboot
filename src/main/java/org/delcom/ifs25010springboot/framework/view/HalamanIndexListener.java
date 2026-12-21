package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import com.vaadin.flow.server.communication.IndexHtmlResponse;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

/**
 * Memperbaiki dokumen awal (index.html) sebelum dikirim ke browser:
 * judul dan bahasa sudah ada sejak awal (Lighthouse/Axe), indikator koneksi Vaadin
 * tidak lagi berada di luar landmark, dan kerangka awal ringan ditampilkan selama
 * bundel JavaScript Vaadin dimuat agar First Contentful Paint dan Speed Index lebih cepat.
 */
@Component
public class HalamanIndexListener implements VaadinServiceInitListener {
    static final String JUDUL_AWAL = "GeoLab - Belajar Bangun Ruang";

    /** Gaya kerangka awal; font sistem agar tidak ada permintaan jaringan tambahan. */
    static final String GAYA_AWAL = """
            #geo-awal{position:fixed;inset:0;z-index:2147483000;display:flex;flex-direction:column;
            align-items:center;justify-content:center;gap:.5rem;background:#f4f7fb;pointer-events:none;
            font-family:'Segoe UI',system-ui,-apple-system,Roboto,Arial,sans-serif;color:#1f2a44}
            #geo-awal .nama{font-size:2.5rem;font-weight:800;color:#1e3a8a}
            #geo-awal .info{font-size:1rem;color:#334155}
            """;

    /** Kerangka disembunyikan dari pembaca layar; dihapus begitu Vaadin selesai menggambar. */
    static final String HTML_AWAL = """
            <div id="geo-awal" aria-hidden="true"><div class="nama">GeoLab</div>\
            <div class="info">Memuat aplikasi...</div></div>""";

    static final String SKRIP_AWAL = """
            (function () {
              var awal = document.getElementById('geo-awal');
              function selesai() { if (awal && awal.parentNode) { awal.parentNode.removeChild(awal); } }
              function siap() {
                var akar = document.querySelector('[id^="ROOT-"]');
                if (akar && akar.firstElementChild) { return true; }
                return !!document.querySelector('vaadin-vertical-layout, vaadin-horizontal-layout, vaadin-button');
              }
              if (awal) {
                if (siap()) { selesai(); } else {
                  var pengamatAwal = new MutationObserver(function () {
                    if (siap()) { pengamatAwal.disconnect(); setTimeout(selesai, 50); }
                  });
                  pengamatAwal.observe(document.documentElement, { childList: true, subtree: true });
                  setTimeout(selesai, 6000);
                }
              }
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
        dokumen.head().appendElement("style").appendChild(new DataNode(GAYA_AWAL));
        dokumen.body().prepend(HTML_AWAL);
        dokumen.body().appendElement("script").appendChild(new DataNode(SKRIP_AWAL));
    }
}
