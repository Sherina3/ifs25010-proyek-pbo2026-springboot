package org.delcom.ifs25010springboot.framework.view;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Memberi cache panjang pada aset Vaadin ber-hash (/VAADIN/build/*) agar kunjungan ulang lebih cepat. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CachePolicyFilter implements Filter {
    static final String NILAI = "public, max-age=31536000, immutable";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        if (req instanceof HttpServletRequest r && res instanceof HttpServletResponse w
                && r.getRequestURI().contains("/VAADIN/build/")) {
            w.setHeader("Cache-Control", NILAI);
            chain.doFilter(req, new HttpServletResponseWrapper(w) {
                @Override public void setHeader(String name, String value) {
                    if (!"Cache-Control".equalsIgnoreCase(name) && !"Pragma".equalsIgnoreCase(name)
                            && !"Expires".equalsIgnoreCase(name)) super.setHeader(name, value);
                }
                @Override public void addHeader(String name, String value) {
                    if (!"Cache-Control".equalsIgnoreCase(name) && !"Pragma".equalsIgnoreCase(name)
                            && !"Expires".equalsIgnoreCase(name)) super.addHeader(name, value);
                }
            });
            return;
        }
        chain.doFilter(req, res);
    }
}
