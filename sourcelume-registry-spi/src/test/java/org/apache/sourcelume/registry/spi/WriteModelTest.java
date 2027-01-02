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

import java.util.List;
import org.junit.jupiter.api.Test;

class WriteModelTest {
    private static RecordEnvelope envelope(ValidationMetadata validation, boolean withDocument) {
        var builder = RecordEnvelope.builder().id("urn:one").type("ProvenanceRecord");
        if (withDocument)
            builder.document(RawDocument.builder().bytes(new byte[] {123, 125}).build());
        return builder.validation(validation).build();
    }

    private static ValidationMetadata verdict() {
        return ValidationMetadata.builder().status(RecordStatus.VALIDATED).build();
    }

    @Test
    void atRevisionRejectsNullAndBlankRevisions() {
        assertThrows(NullPointerException.class, () -> WriteCondition.atRevision(null));
        assertThrows(IllegalArgumentException.class, () -> WriteCondition.atRevision(" "));
        assertEquals("7", ((WriteCondition.AtRevision) WriteCondition.atRevision("7")).revision());
        assertInstanceOf(WriteCondition.Absent.class, WriteCondition.absent());
    }

    @Test
    void storedRecordRequiresRecordAndNonBlankRevision() {
        var record = envelope(verdict(), true);
        assertThrows(NullPointerException.class, () -> new StoredRecord(null, "1"));
        assertThrows(NullPointerException.class, () -> new StoredRecord(record, null));
        assertThrows(IllegalArgumentException.class, () -> new StoredRecord(record, ""));
        assertEquals(
                "1", StoredRecord.builder().record(record).revision("1").build().revision());
    }

    @Test
    void writeRequestRequiresDocumentAndVerdictOnTheCandidate() {
        var condition = WriteCondition.absent();
        assertThrows(NullPointerException.class, () -> new WriteRequest(null, condition));
        assertThrows(NullPointerException.class, () -> new WriteRequest(envelope(verdict(), true), null));
        assertThrows(NullPointerException.class, () -> new WriteRequest(envelope(verdict(), false), condition));
        assertThrows(NullPointerException.class, () -> new WriteRequest(envelope(null, true), condition));
        var request = new WriteRequest(envelope(verdict(), true), condition);
        assertEquals(List.of(), request.candidate().attachments());
    }

    @Test
    void writeResultRequiresStoredRecordAndDisposition() {
        var stored = new StoredRecord(envelope(verdict(), true), "1");
        assertThrows(NullPointerException.class, () -> new WriteResult(null, WriteResult.Disposition.CREATED));
        assertThrows(NullPointerException.class, () -> new WriteResult(stored, null));
        assertEquals(
                WriteResult.Disposition.REPLACED,
                WriteResult.builder()
                        .stored(stored)
                        .disposition(WriteResult.Disposition.REPLACED)
                        .build()
                        .disposition());
    }
}
