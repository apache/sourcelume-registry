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

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class ValidationMetadataTest {
    @Test
    void statusIsRequired() {
        assertThrows(
                NullPointerException.class, () -> ValidationMetadata.builder().build());
    }

    @Test
    void historicalValidatorAndTimeStayNullAndIssuesDefaultToEmpty() {
        var metadata =
                ValidationMetadata.builder().status(RecordStatus.INCOMPLETE).build();
        assertNull(metadata.validatedBy());
        assertNull(metadata.validatedAt());
        assertTrue(metadata.issues().isEmpty());
    }

    @Test
    void issuesAreCopiedAndImmutable() {
        var issues = new ArrayList<ValidationIssue>();
        issues.add(ValidationIssue.warning("shacl", "/name", "odd"));
        var metadata = ValidationMetadata.builder()
                .status(RecordStatus.VALIDATED)
                .issues(issues)
                .build();
        issues.clear();
        assertEquals(1, metadata.issues().size());
        assertThrows(
                UnsupportedOperationException.class, () -> metadata.issues().clear());
    }

    @Test
    void nullIssuesAreRejected() {
        assertThrows(NullPointerException.class, () -> ValidationMetadata.builder()
                .status(RecordStatus.VALIDATED)
                .issues(null)
                .build());
    }

    @Test
    void issueHelpersSetSeverity() {
        assertEquals(
                ValidationIssue.Severity.VIOLATION,
                ValidationIssue.violation("v", "/p", "m").severity());
        assertEquals(
                ValidationIssue.Severity.WARNING,
                ValidationIssue.warning("v", "/p", "m").severity());
        assertEquals(
                ValidationIssue.Severity.INFO,
                ValidationIssue.info("v", "/p", "m").severity());
    }
}
