package ru.greendrop.web;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.greendrop.config.SiteProperties;
import ru.greendrop.content.ServiceCatalog;
import ru.greendrop.content.ServiceItem;
import ru.greendrop.lead.LeadOptions;

/** Данные, которые нужны шапке, подвалу и форме на каждой странице. */
@ControllerAdvice
public class GlobalModel {
    private final SiteProperties site;
    private final ServiceCatalog services;

    public GlobalModel(SiteProperties site, ServiceCatalog services) {
        this.site = site;
        this.services = services;
    }

    @ModelAttribute("site") public SiteProperties site() { return site; }
    @ModelAttribute("services") public List<ServiceItem> services() { return services.all(); }
    @ModelAttribute("serviceOptions") public List<String> serviceOptions() { return LeadOptions.SERVICES; }
    @ModelAttribute("contactMethods") public List<String> contactMethods() { return LeadOptions.CONTACT_METHODS; }
    @ModelAttribute("path") public String path(HttpServletRequest request) { return request.getRequestURI(); }
}
