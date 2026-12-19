/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.sourcelume.registry.postgres;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.apache.sourcelume.registry.spi.PluginContext;
import org.apache.sourcelume.registry.spi.RawDocument;
import org.apache.sourcelume.registry.spi.RecordEnvelope;
import org.apache.sourcelume.registry.spi.RecordStatus;
import org.apache.sourcelume.registry.spi.RegistryPlugin;
import org.apache.sourcelume.registry.spi.SearchQuery;
import org.apache.sourcelume.registry.spi.StorageException;
import org.apache.sourcelume.registry.spi.ValidationMetadata;
import org.apache.sourcelume.registry.spi.WriteCondition;
import org.apache.sourcelume.registry.spi.WriteRequest;
import org.junit.jupiter.api.Test;

class PostgresPluginLifecycleTest {

    private static final String UNUSED_JDBC_URL = "jdbc:postgresql://127.0.0.1:1/sourcelume";

    @Test
    void providerIdIsPostgres() {
        assertEquals("postgres", new PostgresPluginProvider().id());
    }

    @Test
    void openRejectsMissingJdbcUrl() {
        PostgresPluginProvider provider = new PostgresPluginProvider();
        PluginContext empty = PluginContext.builder().build();

        assertThrows(IllegalArgumentException.class, () -> provider.open(empty));
    }

    @Test
    void openDoesNotConnectAndPluginIsNotReadyUntilInitialized() {
        try (RegistryPlugin plugin = openPlugin()) {
            assertFalse(plugin.isReady());
        }
    }

    @Test
    void uninitializedPluginRejectsStoreAndSearchCalls() {
        try (RegistryPlugin plugin = openPlugin()) {
            StorageException getError = assertThrows(
                    StorageException.class, () -> plugin.recordStore().get("urn:example:1"));
            StorageException batchError = assertThrows(
                    StorageException.class, () -> plugin.recordStore().getAll(List.of("urn:example:1")));
            StorageException writeError = assertThrows(
                    StorageException.class, () -> plugin.recordStore().write(sampleWrite()));
            StorageException searchError = assertThrows(
                    StorageException.class, () -> plugin.recordSearch().search(sampleSearch()));

            assertEquals(StorageException.Code.UNAVAILABLE, getError.code());
            assertEquals(StorageException.Code.UNAVAILABLE, batchError.code());
            assertEquals(StorageException.Code.UNAVAILABLE, writeError.code());
            assertEquals(StorageException.Code.UNAVAILABLE, searchError.code());
        }
    }

    @Test
    void closedPluginRejectsInitializeAndOperations() {
        RegistryPlugin plugin = openPlugin();
        plugin.close();

        assertFalse(plugin.isReady());
        StorageException initError = assertThrows(StorageException.class, plugin::initialize);
        StorageException getError =
                assertThrows(StorageException.class, () -> plugin.recordStore().get("urn:example:1"));
        StorageException searchError =
                assertThrows(StorageException.class, () -> plugin.recordSearch().search(sampleSearch()));

        assertEquals(StorageException.Code.UNAVAILABLE, initError.code());
        assertEquals(StorageException.Code.UNAVAILABLE, getError.code());
        assertEquals(StorageException.Code.UNAVAILABLE, searchError.code());
    }

    private static RegistryPlugin openPlugin() {
        return new PostgresPluginProvider()
                .open(PluginContext.builder()
                        .properties(Map.of("jdbc-url", UNUSED_JDBC_URL))
                        .build());
    }

    private static WriteRequest sampleWrite() {
        RecordEnvelope envelope = RecordEnvelope.builder()
                .id("urn:example:1")
                .type("ProvenanceRecord")
                .document(RawDocument.builder()
                        .bytes("{\"id\":\"urn:example:1\"}".getBytes(StandardCharsets.UTF_8))
                        .build())
                .validation(ValidationMetadata.builder()
                        .status(RecordStatus.INCOMPLETE)
                        .build())
                .build();
        return WriteRequest.builder()
                .candidate(envelope)
                .condition(WriteCondition.absent())
                .build();
    }

    private static SearchQuery sampleSearch() {
        return SearchQuery.builder()
                .type("ProvenanceRecord")
                .status(RecordStatus.VALIDATED)
                .build();
    }
}
