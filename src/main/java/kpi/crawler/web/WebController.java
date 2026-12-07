package kpi.crawler.web;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Page;
import kpi.crawler.p2p.P2PNode;
import kpi.crawler.repository.UnitOfWork;
import kpi.crawler.service.CrawlerService;
import kpi.crawler.service.export.Exporters;
import kpi.crawler.service.export.ReportExporter;
import kpi.crawler.service.fetch.PageFetcherProxy;
import kpi.crawler.service.sitemap.SectionNode;

// Веб-форми: створення завдання, перелік завдань, результати, сторінка, статистика.
@Controller
public class WebController {
    private final CrawlerService service;
    private final UnitOfWork uow;
    private final PageFetcherProxy fetcherProxy;
    private final String outputDir;
    private final P2PNode node;

    public WebController(CrawlerService service, UnitOfWork uow, PageFetcherProxy fetcherProxy,
                         @Value("${crawler.output-dir}") String outputDir, P2PNode node) {
        this.service = service;
        this.uow = uow;
        this.fetcherProxy = fetcherProxy;
        this.outputDir = outputDir;
        this.node = node;
    }

    // Форма 1: нове завдання на сканування.
    // Ідентифікатор вузла в шапці кожної сторінки.
    @ModelAttribute("nodeId")
    public String nodeId() {
        return node.getNodeId();
    }

    @GetMapping("/")
    public String newTask(Model model) {
        model.addAttribute("tasks", uow.tasks.latest(10));
        model.addAttribute("alivePeers", node.getRegistry().alive().size());
        return "new_task";
    }

    @PostMapping("/")
    public String createAndRun(@RequestParam("startUrl") String startUrl,
                               @RequestParam("searchTerm") String searchTerm,
                               @RequestParam(value = "maxDepth", defaultValue = "2") int maxDepth,
                               @RequestParam(value = "maxPages", defaultValue = "20") int maxPages,
                               @RequestParam(value = "batch", defaultValue = "0") int batch,
                               @RequestParam(value = "distributed", defaultValue = "false") boolean distributed,
                               Model model, RedirectAttributes flash) {
        try {
            CrawlTask task = service.createTask(startUrl, searchTerm, maxDepth, maxPages);
            task = service.run(task.getId(), batch, distributed);
            flash.addFlashAttribute("flashMsg", "Завдання №" + task.getId() + ": " + statusText(task));
            flash.addFlashAttribute("flashKind", "ok");
            return "redirect:/tasks/" + task.getId();
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            model.addAttribute("flashMsg", e.getMessage());
            model.addAttribute("flashKind", "error");
            model.addAttribute("startUrl", startUrl);
            model.addAttribute("searchTerm", searchTerm);
            return newTask(model);
        }
    }

    // Форма 2: перелік завдань.
    @GetMapping("/tasks")
    public String tasks(Model model) {
        model.addAttribute("rows", service.taskRows());
        return "tasks";
    }

    // Форма 3: результати завдання.
    @GetMapping("/tasks/{id}")
    public String taskDetail(@PathVariable("id") long id, Model model) {
        CrawlTask task = uow.tasks.getById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("task", task);
        model.addAttribute("pages", service.pages(id));
        model.addAttribute("matches", service.matchRows(id));
        model.addAttribute("filterStats", service.filterStats(id));
        model.addAttribute("snapshots", service.snapshots(id));
        SectionNode siteMap = service.siteMap(id);
        model.addAttribute("siteMap", siteMap);
        model.addAttribute("siteMapRows", siteMap.walk());
        return "task_detail";
    }

    // Відновлення призупиненого завдання з останнього знімка (шаблон Memento)
    @PostMapping("/tasks/{id}/resume")
    public String resumeTask(@PathVariable("id") long id,
                             @RequestParam(value = "batch", defaultValue = "0") int batch,
                             RedirectAttributes flash) {
        try {
            CrawlTask task = service.run(id, batch);
            flash.addFlashAttribute("flashMsg", "Завдання №" + task.getId() + ": " + statusText(task));
            flash.addFlashAttribute("flashKind", "ok");
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            flash.addFlashAttribute("flashMsg", e.getMessage());
            flash.addFlashAttribute("flashKind", "error");
        }
        return "redirect:/tasks/" + id;
    }

    // Експорт результатів у HTML / CSV / JSON (шаблон Template Method).
    @GetMapping("/tasks/{id}/export/{fmt}")
    public ResponseEntity<Resource> export(@PathVariable("id") long id, @PathVariable("fmt") String fmt) {
        ReportExporter exporter = Exporters.forFormat(fmt, uow, outputDir)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Path path;
        try {
            path = exporter.export(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(exporter.mimeType() + ";charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"task_" + id + "." + fmt + "\"")
                .body(new FileSystemResource(path));
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable("id") long id, RedirectAttributes flash) {
        service.deleteTask(id);
        flash.addFlashAttribute("flashMsg", "Завдання №" + id + " видалено");
        flash.addFlashAttribute("flashKind", "ok");
        return "redirect:/tasks";
    }

    // Форма 4: метадані та посилання сторінки
    @GetMapping("/pages/{id}")
    public String pageDetail(@PathVariable("id") long id, Model model) {
        Page page = uow.pages.getById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("page", page);
        model.addAttribute("metadata", uow.metadata.getByPage(id));
        model.addAttribute("links", uow.links.getByPage(id));
        return "page_detail";
    }

    // Збережений (очищений) HTML-файл сторінки
    @GetMapping("/pages/{id}/saved")
    public ResponseEntity<Resource> savedPage(@PathVariable("id") long id) {
        Page page = uow.pages.getById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (page.getSavedPath() == null || !Files.exists(Path.of(page.getSavedPath()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(new FileSystemResource(Path.of(page.getSavedPath())));
    }

    // Форма 5: статистика відвіданих сайтів.
    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("sites", uow.sites.topVisited(50));
        model.addAttribute("proxy", fetcherProxy.getStats());
        return "stats";
    }

    // Форма 6: стан вузла P2P-мережі, приєднання до інших вузлів.
    @GetMapping("/network")
    public String network(Model model) {
        model.addAttribute("node", node);
        model.addAttribute("peers", node.getRegistry().all());
        model.addAttribute("alivePeers", node.getRegistry().alive().size());
        return "network";
    }

    @PostMapping("/network")
    public String networkAction(@RequestParam(value = "action", defaultValue = "join") String action,
                                @RequestParam(value = "seed", required = false) String seed,
                                RedirectAttributes flash) {
        if ("refresh".equals(action)) {
            node.refresh();
            flash.addFlashAttribute("flashMsg", "Стан пірів оновлено");
        } else if (seed != null && !seed.isBlank()) {
            int alive = node.join(seed).size();
            flash.addFlashAttribute("flashMsg", "Приєднано до мережі, живих пірів: " + alive);
        }
        flash.addFlashAttribute("flashKind", "ok");
        return "redirect:/network";
    }

    static String statusText(CrawlTask task) {
        return switch (task.getStatus()) {
            case DONE -> "сканування завершено";
            case PAUSED -> "призупинено, стан збережено у знімок";
            case FAILED -> "помилка, стан збережено";
            case RUNNING -> "виконується";
            case NEW -> "створено";
        };
    }
}
