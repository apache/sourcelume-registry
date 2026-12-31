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
package org.apache.sourcelume.registry.runtime.quarkus.storage;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The record view carries the declared languages and the state of each derivation source. */
@QuarkusTest
@TestProfile(RecordReadViewHttpTest.OwnStore.class)
class RecordReadViewHttpTest {

    /** A separate application, so the published records do not show up in other tests' searches. */
    public static class OwnStore extends MemoryStorageProfile {}

    private static final String DATASET =
            """
            {"@context":"https://sourcelume.apache.org/context/0.0.1/sourcelume.jsonld",
             "id":"urn:view:%s","type":"ProvenanceRecord",
             "identifier":"https://example.org/datasets/%s","name":"%s",
             "license":"https://www.apache.org/licenses/LICENSE-2.0",
             "creator":[{"type":"schema:Organization","name":"Example Org"}],
             "created":"2026-09-08T00:00:00Z","added":"2026-09-08T00:00:00Z",
             "contentCreated":"2026-09-08T00:00:00Z","origin":"test",
             "custodyChain":[{"agent":"https://example.org/","action":"created",
                              "startTime":"2026-09-08T00:00:00Z"}]%s}
            """;

    private static final String MODEL =
            """
            {"@context":"https://sourcelume.apache.org/context/0.0.1/sourcelume.jsonld",
             "id":"urn:view:model","type":"TrainingProvenanceRecord",
             "identifier":"https://example.org/models/m","name":"Model",
             "creator":[{"type":"schema:Organization","name":"Example Org"}],
             "created":"2026-10-13T00:00:00Z","disclosure":"complete",
             "trainingData":[{"dataset":"urn:view:derived","inLanguage":["en"]}]}
            """;

    @BeforeEach
    void seed() {
        publish(DATASET.formatted("source", "source", "source", ",\"inLanguage\":[\"fi\"]"));
        publish(DATASET.formatted(
                "derived",
                "derived",
                "derived",
                ",\"inLanguage\":[\"en-GB\"],\"wasDerivedFrom\":[\"urn:view:source\",\"urn:elsewhere\"]"));
        publish(MODEL);
    }

    private static void publish(String body) {
        // 409: an earlier test already published this immutable record.
        given().contentType("application/ld+json")
                .body(body.getBytes(StandardCharsets.UTF_8))
                .post("/records")
                .then()
                .statusCode(anyOf(is(201), is(409)));
    }

    @Test
    void showsLanguagesAsSubmittedAndResolvesDerivationSources() {
        given().get("/records/urn:view:derived")
                .then()
                .statusCode(200)
                .body("recordStatus", equalTo("VALIDATED"))
                .body("inLanguage", contains("en-GB"))
                .body("wasDerivedFrom.dataset", contains("urn:view:source", "urn:elsewhere"))
                .body("wasDerivedFrom[0].recordStatus", equalTo("VALIDATED"))
                .body("wasDerivedFrom[1].recordStatus", nullValue())
                .body("wasDerivedFrom[1].lookupFailed", nullValue());
    }

    @Test
    void omitsDerivationForADatasetWithoutSources() {
        given().get("/records/urn:view:source")
                .then()
                .statusCode(200)
                .body("inLanguage", contains("fi"))
                .body("$", not(hasKey("wasDerivedFrom")));
    }

    @Test
    void showsTheLanguagesOfEachTrainingDataEntry() {
        given().get("/records/urn:view:model")
                .then()
                .statusCode(200)
                .body("recordStatus", equalTo("VALIDATED"))
                .body("trainingData[0].inLanguage", contains("en"));
    }
}
