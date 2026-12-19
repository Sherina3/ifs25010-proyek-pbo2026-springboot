package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Menandai bahasa dokumen sebagai Indonesia (atribut lang pada elemen html). */
@Component
public class BahasaHalamanListener implements VaadinServiceInitListener {
    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e ->
                e.getUI().getPage().executeJs("document.documentElement.lang='id'"));
    }
}
