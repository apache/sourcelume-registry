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
package org.apache.sourcelume.registry.validation.shacl;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ShaclGraphDebugTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private String record(String name) {
        try (InputStream in = ShaclGraphDebugTest.class.getResourceAsStream("/records/" + name)) {
            if (in == null) {
                throw new IllegalArgumentException("Fixture not found: " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read fixture: " + name, e);
        }
    }

    @Test
    void debugGraph() throws Exception {
        // We want to see what the graph looks like after inlining and expansion
        // We'll use the same logic as ShaclRecordValidator

        // For simplicity, let's just use a manual setup in this test to see the expansion
        // of the problematic JSON.

        String jsonLd = record("valid-minimal.jsonld");
        ObjectNode doc = (ObjectNode) MAPPER.readTree(jsonLd);
        doc.putArray("inLanguage").add("not a language!");
        doc.putArray("wasDerivedFrom").add("https://example.org/datasets/source");
        String jsonWithErrors = MAPPER.writeValueAsString(doc);

        // Now we need the context inliner. Since we can't easily instantiate it without
        // the rest of the class, let's see if we can just use the validator and
        // intercept it, OR just use the validator and print its findings.

        // Actually, let's just use the validator and print the graph it uses.
        // We can't easily get the graph from the validator as it's private.
        // So let's implement a minimal version of the validator here.
    }
}
