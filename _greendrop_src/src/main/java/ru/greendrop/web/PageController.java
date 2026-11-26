package ru.greendrop.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import ru.greendrop.config.SiteProperties;
import ru.greendrop.content.ArticleCatalog;
import ru.greendrop.content.ServiceCatalog;

@Controller
public class PageController {
    private final SiteProperties site;
    private final ServiceCatalog services;
    private final ArticleCatalog articles;
    private final ObjectMapper json;

    public PageController(SiteProperties site, ServiceCatalog services, ArticleCatalog articles, ObjectMapper json) {
        this.json = json;
        this.site = site;
        this.services = services;
        this.articles = articles;
    }

    @GetMapping("/")
    public String home(Model model) throws JsonProcessingException {
        model.addAttribute("articles", articles.all());
        // Описание компании для поисковых систем.
        model.addAttribute("jsonLd", json.writeValueAsString(Map.of(
                "@context", "https://schema.org", "@type", "LocalBusiness", "name", site.name(),
                "telephone", site.phone(), "url", site.baseUrl(), "areaServed", site.region()))
                .replace("<", "\\u003c"));
        return "home";
    }

    @GetMapping("/uslugi") public String servicesPage() { return "services"; }

    @GetMapping("/uslugi/{slug}")
    public String service(@PathVariable String slug, Model model) {
        var item = services.find(slug).orElseThrow(PageController::notFound);
        model.addAttribute("item", item);
        model.addAttribute("others", services.all().stream().filter(s -> !s.slug().equals(slug)).toList());
        return "service";
    }

    @GetMapping("/portfolio") public String portfolio() { return "portfolio"; }

    @GetMapping("/blog")
    public String blog(Model model) {
        model.addAttribute("articles", articles.all());
        return "blog";
    }

    @GetMapping("/blog/{slug}")
    public String article(@PathVariable String slug, Model model) {
        // Имя шаблона берём только из каталога, а не из адреса страницы.
        var article = articles.find(slug).orElseThrow(PageController::notFound);
        model.addAttribute("article", article);
        return "article";
    }

    @GetMapping("/o-kompanii") public String about() { return "about"; }
    @GetMapping("/yuridicheskim-licam") public String business() { return "business"; }
    @GetMapping("/kontakty") public String contacts() { return "contacts"; }
    @GetMapping("/politika") public String privacy() { return "privacy"; }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String robots() {
        return "User-agent: *\nDisallow: /api/\nSitemap: " + site.baseUrl() + "/sitemap.xml\n";
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String sitemap() {
        List<String> paths = new ArrayList<>(List.of("/", "/uslugi", "/portfolio", "/blog", "/o-kompanii",
                "/yuridicheskim-licam", "/kontakty", "/politika"));
        services.all().forEach(s -> paths.add("/uslugi/" + s.slug()));
        articles.all().forEach(a -> paths.add("/blog/" + a.slug()));
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        paths.forEach(p -> xml.append("  <url><loc>").append(site.baseUrl()).append(p).append("</loc></url>\n"));
        return xml.append("</urlset>\n").toString();
    }

    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }
}
