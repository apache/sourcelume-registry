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
package org.apache.sourcelume.registry.runtime.quarkus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.sourcelume.registry.runtime.quarkus.ingest.IngestResource.ErrorResponse;
import org.apache.sourcelume.registry.spi.StorageException;
import org.junit.jupiter.api.Test;

class StorageFailureMapperTest {
    private final StorageFailureMapper mapper = new StorageFailureMapper();

    private Response map(StorageException.Code code, String detail) {
        return mapper.toResponse(new StorageException(code, detail));
    }

    private static String message(Response response) {
        return ((ErrorResponse) response.getEntity()).message();
    }

    @Test
    void unknownWriteIs503WithMarkerHeaderAndNoRetryGuidance() {
        Response response = map(StorageException.Code.UNKNOWN_WRITE, "connection reset after send");

        assertEquals(503, response.getStatus());
        assertEquals("UNKNOWN_WRITE", response.getHeaderString("X-Sourcelume-Error"));
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
        assertEquals(
                "The write outcome is unknown. Do not retry automatically; storage reconciliation is required.",
                message(response));
    }

    @Test
    void unavailableIs503WithoutMarkerHeader() {
        Response response = map(StorageException.Code.UNAVAILABLE, "connect timed out");

        assertEquals(503, response.getStatus());
        assertNull(response.getHeaderString("X-Sourcelume-Error"));
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
        assertEquals("The registry's backend is unavailable; try again later.", message(response));
    }

    @Test
    void backendErrorAndInvalidDataAre502WithoutMarkerHeader() {
        for (StorageException.Code code :
                new StorageException.Code[] {StorageException.Code.BACKEND_ERROR, StorageException.Code.INVALID_DATA}) {
            Response response = map(code, "backend detail");

            assertEquals(502, response.getStatus(), code.name());
            assertNull(response.getHeaderString("X-Sourcelume-Error"), code.name());
            assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType(), code.name());
            assertEquals(
                    "The registry's backend answered with an error or with data the registry could not read.",
                    message(response),
                    code.name());
        }
    }

    @Test
    void responsesNeverLeakTheStorageExceptionDetail() {
        for (StorageException.Code code : StorageException.Code.values()) {
            String body = message(map(code, "jdbc:postgresql://secret-host/db"));

            assertFalse(body.contains("secret-host"), code.name());
        }
    }
}
