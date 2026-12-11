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
package org.apache.sourcelume.registry.spi;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SearchQueryTest {
    private static SearchQuery.Builder valid() {
        return SearchQuery.builder().type("ProvenanceRecord").status(RecordStatus.VALIDATED);
    }

    @Test
    void builderDefaultsToLimit100AndNoFacetFilters() {
        var query = valid().build();
        assertEquals(100, query.limit());
        assertTrue(query.facets().isEmpty());
    }

    @Test
    void limitMustBeBetweenOneAndOneThousand() {
        assertEquals(1, valid().limit(1).build().limit());
        assertEquals(1000, valid().limit(1000).build().limit());
        assertThrows(IllegalArgumentException.class, () -> valid().limit(0).build());
        assertThrows(IllegalArgumentException.class, () -> valid().limit(1001).build());
    }

    @Test
    void typeMustBePresentAndNotBlank() {
        assertThrows(NullPointerException.class, () -> valid().type(null).build());
        assertThrows(IllegalArgumentException.class, () -> valid().type(" ").build());
    }

    @Test
    void statusAndFacetsAreRequired() {
        assertThrows(NullPointerException.class, () -> valid().status(null).build());
        assertThrows(NullPointerException.class, () -> valid().facets(null).build());
    }
}
