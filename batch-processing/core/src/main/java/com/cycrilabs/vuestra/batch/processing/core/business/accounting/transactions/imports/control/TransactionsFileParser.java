package com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.control;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.stream.JsonParser;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;

public class TransactionsFileParser {
    private final FileInputStream in;
    private JsonParser parser;

    public static TransactionsFileParser create(final File file) throws FileNotFoundException {
        return new TransactionsFileParser(file);
    }

    private TransactionsFileParser(final File file) throws FileNotFoundException {
        in = new FileInputStream(file);
        setParser(Json.createParser(in));
    }

    public void close() throws IOException {
        if (in != null) {
            in.close();
        }
    }

    public boolean hasNext() {
        return parser.hasNext();
    }

    private void setParser(final JsonParser parser) {
        this.parser = parser;
        searchTransactions();
    }

    private void searchTransactions() {
        while (parser.hasNext()) {
            final JsonParser.Event event = parser.next();
            if (event == JsonParser.Event.START_ARRAY) {
                break;
            }
        }
    }

    public CreateTransactionDTO next() {
        final JsonParser.Event event = parser.next();
        if (event == JsonParser.Event.START_OBJECT) {
            return parseTransaction(parser.getObject());
        }
        return null;
    }

    private CreateTransactionDTO parseTransaction(final JsonObject transactionJson) {
        final CreateTransactionDTO transaction = new CreateTransactionDTO();
        transaction.setAmount(transactionJson.getJsonNumber("amount").bigDecimalValue());
        transaction.setKind(parseKind(transactionJson));
        transaction.setDate(LocalDate.parse(transactionJson.getString("date")));
        if (transactionJson.containsKey("time")) {
            transaction.setTime(LocalTime.parse(transactionJson.getString("time")));
        }
        transaction.setCategoryId(
                UUID.fromString(transactionJson.getJsonString("category").getString()));
        if (transactionJson.containsKey("description")) {
            transaction.setDescription(transactionJson.getJsonString("description").getString());
        }

        if (transactionJson.containsKey("items")) {
            transaction.setItems(readTransactionItems(transactionJson.getJsonArray("items")));
        }
        return transaction;
    }

    /**
     * Reads the transaction kind. Files of the former format contain a "type" (PAYMENT, PURCHASE
     * or TRANSFER) instead; transfers become funds movements, all other types standard
     * transactions.
     */
    private static TransactionKind parseKind(final JsonObject transactionJson) {
        if (transactionJson.containsKey("kind")) {
            return TransactionKind.valueOf(transactionJson.getJsonString("kind").getString());
        }
        if (transactionJson.containsKey("type")
                && "TRANSFER".equals(transactionJson.getJsonString("type").getString())) {
            return TransactionKind.FUNDS_MOVEMENT;
        }
        return TransactionKind.STANDARD;
    }

    private List<CreateTransactionItemDTO> readTransactionItems(final JsonArray items) {
        return items.getValuesAs(JsonObject.class)
                .stream()
                .map(this::parseTransactionItem)
                .toList();
    }

    private CreateTransactionItemDTO parseTransactionItem(final JsonObject itemJson) {
        final CreateTransactionItemDTO item = new CreateTransactionItemDTO();
        item.setCategoryId(UUID.fromString(itemJson.getJsonString("category").getString()));
        item.setDescription(itemJson.getJsonString("description").getString());
        item.setAmount(itemJson.getJsonNumber("amount").bigDecimalValue());
        return item;
    }
}
