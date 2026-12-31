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
package org.apache.sourcelume.registry.core.ingest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import org.apache.sourcelume.registry.common.dto.RecordType;
import org.apache.sourcelume.registry.spi.RecordFacet;
import org.apache.sourcelume.registry.spi.RecordFacets;
import org.junit.jupiter.api.Test;

class RecordFacetExtractorTest {
    @Test
    void extractsLanguagesAndDerivationFromADataset() {
        RecordFacets facets = RecordFacetExtractor.extract(
                """
                {"inLanguage":["fi","sv-FI"],"wasDerivedFrom":["urn:a","urn:b"]}
                """,
                RecordType.PROVENANCE_RECORD);
        assertEquals(Set.of("fi", "sv-fi"), facets.values(RecordFacet.LANGUAGE));
        assertEquals(Set.of("urn:a", "urn:b"), facets.values(RecordFacet.DERIVED_FROM));
    }

    @Test
    void extractsTheLanguagesOfATrainingRecordsDataSlices() {
        RecordFacets facets = RecordFacetExtractor.extract(
                """
                {"inLanguage":["xx"],"wasDerivedFrom":["urn:ignored"],
                 "trainingData":[{"dataset":"urn:a","inLanguage":["da"]},
                                 {"dataset":"urn:b","inLanguage":["en","da"]},
                                 {"dataset":"urn:c"}]}
                """,
                RecordType.TRAINING_PROVENANCE_RECORD);
        assertEquals(Set.of("da", "en"), facets.values(RecordFacet.LANGUAGE));
        assertEquals(Set.of(), facets.values(RecordFacet.DERIVED_FROM));
    }

    @Test
    void ignoresMisshapedValues() {
        RecordFacets facets = RecordFacetExtractor.extract(
                """
                {"inLanguage":"fi","wasDerivedFrom":[1," ",{"id":"urn:a"}]}
                """,
                RecordType.PROVENANCE_RECORD);
        assertEquals(Set.of(), facets.values(RecordFacet.LANGUAGE));
        assertEquals(Set.of(), facets.values(RecordFacet.DERIVED_FROM));
    }
}
