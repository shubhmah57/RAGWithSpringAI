package com.example.rag.demorag.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import com.example.rag.demorag.service.VectorOrderIngestionService;

@Component
@ConditionalOnProperty(name = "app.rag.ingestion-source", havingValue = "orders", matchIfMissing = true)
public class OrderDataLoader {

    private final VectorOrderIngestionService orderIngestionService;

    public OrderDataLoader(VectorOrderIngestionService orderIngestionService) {
        this.orderIngestionService = orderIngestionService;
    }

    @PostConstruct
    public void loadOrdersIntoVectorStore() {
        orderIngestionService.ingestOrders();
    }
}
