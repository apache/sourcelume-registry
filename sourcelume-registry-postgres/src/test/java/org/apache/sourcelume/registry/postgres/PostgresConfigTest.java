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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class PostgresConfigTest {

    @Test
    void readsConnectionProperties() {
        PostgresConfig config = PostgresConfig.fromProperties(Map.of(
                "jdbc-url", "jdbc:postgresql://localhost:5432/sourcelume",
                "username", "sourcelume",
                "password", "example"));

        assertEquals("jdbc:postgresql://localhost:5432/sourcelume", config.jdbcUrl());
        assertEquals("sourcelume", config.username());
        assertEquals("example", config.password());
    }

    @Test
    void allowsOptionalUsernameAndPasswordToBeAbsent() {
        PostgresConfig config =
                PostgresConfig.fromProperties(Map.of("jdbc-url", "jdbc:postgresql://localhost:5432/sourcelume"));

        assertEquals("jdbc:postgresql://localhost:5432/sourcelume", config.jdbcUrl());
        assertNull(config.username());
        assertNull(config.password());
    }

    @Test
    void rejectsMissingJdbcUrlWithIllegalArgumentException() {
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> PostgresConfig.fromProperties(Map.of()));

        assertTrue(error.getMessage().contains("sourcelume.postgres.jdbc-url"));
    }

    @Test
    void rejectsBlankJdbcUrlWithIllegalArgumentException() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> PostgresConfig.fromProperties(Map.of("jdbc-url", "   ")));

        assertTrue(error.getMessage().contains("sourcelume.postgres.jdbc-url"));
    }

    @Test
    void rejectsNullPropertiesMap() {
        assertThrows(NullPointerException.class, () -> PostgresConfig.fromProperties(null));
    }
}
