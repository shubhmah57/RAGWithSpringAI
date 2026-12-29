package com.example.rag.demorag.controller;


import org.springframework.web.bind.annotation.*;

import com.example.rag.demorag.service.RagQueryService;

@RestController
@RequestMapping("/rag")
public class RAGController {

    private final RagQueryService ragQueryService;

    public RAGController(RagQueryService ragQueryService) {
        this.ragQueryService = ragQueryService;
    }

    @GetMapping("/connect")
    public String connectToRagAI(@RequestParam String prompt, @RequestHeader String username) {
        return ragQueryService.answer(prompt, username);
    }
}
