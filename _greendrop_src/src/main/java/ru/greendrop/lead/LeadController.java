package ru.greendrop.lead;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leads")
public class LeadController {
    private final LeadRepository leads;
    private final RateLimiter limiter;

    public LeadController(LeadRepository leads, RateLimiter limiter) {
        this.leads = leads;
        this.limiter = limiter;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody LeadRequest request, HttpServletRequest http) {
        // Ботам отвечаем как обычно, чтобы они не подбирали обход ловушки.
        if (request.website() != null && !request.website().isBlank()) {
            return ResponseEntity.accepted().body(Map.of("ok", true));
        }
        Instant now = Instant.now();
        if (!limiter.allow(http.getRemoteAddr(), now)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("ok", false, "message", "Слишком много заявок подряд. Попробуйте позже или позвоните нам."));
        }
        leads.save(new Lead(request, now));
        return ResponseEntity.accepted().body(Map.of("ok", true));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalid(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errors.putIfAbsent(fieldFor(f.getField()), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("ok", false, "errors", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> unreadable() {
        return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Не удалось прочитать заявку."));
    }

    private static String fieldFor(String field) {
        return switch (field) {
            case "serviceKnown" -> "service";
            case "contactMethodKnown" -> "contactMethod";
            case "phoneValid" -> "phone";
            default -> field;
        };
    }
}
