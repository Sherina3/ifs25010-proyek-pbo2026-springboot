package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.component.Html;

/** Tampilan GeoLab: pola kubus isometrik yang lembut dengan aksen biru, hijau tosca, dan kuning. */
final class Tema {
    private Tema() { }

    private static final String LOGO = """
            <div class="geo-logo"><svg viewBox="0 0 120 64" xmlns="http://www.w3.org/2000/svg">
            <polygon points="32,4 56,18 32,32 8,18" fill="#7fb2ff"/>
            <polygon points="8,18 32,32 32,60 8,46" fill="#2563eb"/>
            <polygon points="32,32 56,18 56,46 32,60" fill="#1e3a8a"/>
            <circle cx="78" cy="48" r="11" fill="#f59e0b"/>
            <polygon points="102,14 118,44 86,44" fill="#14b8a6"/>
            </svg></div>""";

    private static final String UTAMA = """
            body{background:linear-gradient(180deg,#f3f7ff,#eefaf8);}
            h2{color:#1e3a8a;}
            vaadin-button{background:#e3edff;color:#1d4ed8;border-radius:10px;}
            vaadin-button:hover{background:#d3e3ff;}
            """;

    static Html logo() { return new Html(LOGO); }
    static Html utama() { return new Html("<span class=\"geo-theme-anchor\"></span>"); }
}
