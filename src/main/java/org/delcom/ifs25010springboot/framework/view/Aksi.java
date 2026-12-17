package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25010springboot.adapter.storage.FileStorage;
import org.delcom.ifs25010springboot.domain.entity.User;
import org.delcom.ifs25010springboot.domain.exception.DomainException;

final class Aksi {
    private Aksi() { }
    static void jalan(Runnable r) {
        try { r.run(); }
        catch (DomainException e) { Notification.show(e.getMessage()); }
    }
    static User user() { return VaadinSession.getCurrent().getAttribute(User.class); }
    static void set(User u) { VaadinSession.getCurrent().setAttribute(User.class, u); }
    static Upload unggah(FileStorage storage, String[] hasil) {
        Upload up = new Upload(UploadHandler.inMemory((meta, data) -> hasil[0] = storage.save(meta.fileName(), data)));
        up.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp");
        up.setMaxFiles(1);
        up.setMaxFileSize(5 * 1024 * 1024);
        return up;
    }
}
