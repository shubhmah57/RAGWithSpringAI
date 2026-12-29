package com.example.rag.demorag.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class VectorOrderIngestionService {

    private final JdbcTemplate jdbcTemplate;
    private final VectorStore vectorStore;

    public VectorOrderIngestionService(JdbcTemplate jdbcTemplate, VectorStore vectorStore) {
        this.jdbcTemplate = jdbcTemplate;
        this.vectorStore = vectorStore;
    }

    public void ingestOrders() {
        List<Document> documents = jdbcTemplate.query("""
                SELECT order_id, customer_name, product_name, quantity, unit_price,
                       currency, status, shipping_city, placed_at
                FROM orders
                ORDER BY order_id
                """, this::toDocument);

        if (documents.isEmpty()) {
            throw new IllegalStateException("No orders found in PostgreSQL; cannot populate the vector store.");
        }

        int batchSize = 1;
        for (int start = 0; start < documents.size(); start += batchSize) {
            int end = Math.min(start + batchSize, documents.size());
            vectorStore.add(documents.subList(start, end)); // Embedding Model is called here while adding to vectorstore.
        }
    }

    private Document toDocument(ResultSet resultSet, int rowNumber) throws SQLException {
        long orderId = resultSet.getLong("order_id");
        String customerName = resultSet.getString("customer_name");
        String productName = resultSet.getString("product_name");
        int quantity = resultSet.getInt("quantity");
        BigDecimal unitPrice = resultSet.getBigDecimal("unit_price");
        String currency = resultSet.getString("currency").trim();
        String status = resultSet.getString("status");
        String shippingCity = resultSet.getString("shipping_city");
        OffsetDateTime placedAt = resultSet.getObject("placed_at", OffsetDateTime.class);
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));

        String content = "Order %d for %s: %d x %s at %s %s each, total %s %s. "
                .formatted(orderId, customerName, quantity, productName, currency, unitPrice, total, currency)
                + "Status: %s. Shipping city: %s. Placed at: %s."
                .formatted(status, shippingCity, placedAt);

        String documentId = UUID.nameUUIDFromBytes(
                ("order:" + orderId).getBytes(StandardCharsets.UTF_8)).toString();
        Map<String, Object> metadata = Map.of(
                "order_id", Long.toString(orderId),
                "customer_name", customerName,
                "status", status,
                "shipping_city", shippingCity);

        return new Document(documentId, content, metadata);
    }
}
