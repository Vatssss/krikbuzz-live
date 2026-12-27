package com.krikbuzz.match.summary;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
public class InningsSummaryController {

    private final InningsSummaryService summaryService;

    public InningsSummaryController(InningsSummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/{id}/summary")
    public InningsSummaryResponse getSummary(@PathVariable String id) {
        return summaryService.getSummary(id);
    }
}
