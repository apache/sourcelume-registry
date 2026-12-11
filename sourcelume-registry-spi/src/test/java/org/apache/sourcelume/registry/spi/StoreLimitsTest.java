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

class StoreLimitsTest {
    private static final RawDocument DOCUMENT =
            RawDocument.builder().bytes(new byte[] {123, 125}).build();

    @Test
    void defaultsMatchDocumentedBounds() {
        var limits = StoreLimits.builder().build();
        assertEquals(4 * 1024 * 1024, limits.maxDocumentBytes());
        assertEquals(16, limits.maxAttachments());
        assertEquals(1024 * 1024, limits.maxAttachmentBytes());
    }

    @Test
    void rejectsInvalidLimitsButAllowsDisablingAttachments() {
        assertThrows(IllegalArgumentException.class, () -> new StoreLimits(0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new StoreLimits(1, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new StoreLimits(1, 1, -1));
        assertDoesNotThrow(() -> new StoreLimits(1, 0, 0));
    }

    @Test
    void documentAtTheLimitPassesAndOneByteOverFails() {
        var limits = new StoreLimits(2, 1, 10);
        assertDoesNotThrow(() -> limits.check(DOCUMENT, List.of()));
        var tooSmall = new StoreLimits(1, 1, 10);
        assertThrows(IllegalArgumentException.class, () -> tooSmall.check(DOCUMENT, List.of()));
    }

    @Test
    void attachmentCountIsBounded() {
        var limits = new StoreLimits(10, 1, 10);
        assertDoesNotThrow(() -> limits.check(DOCUMENT, List.of(attachment("a", 1))));
        assertThrows(
                IllegalArgumentException.class,
                () -> limits.check(DOCUMENT, List.of(attachment("a", 1), attachment("b", 1))));
    }

    @Test
    void attachmentBytesAreBoundedInTotalNotPerFile() {
        var limits = new StoreLimits(10, 2, 4);
        assertDoesNotThrow(() -> limits.check(DOCUMENT, List.of(attachment("a", 2), attachment("b", 2))));
        assertThrows(
                IllegalArgumentException.class,
                () -> limits.check(DOCUMENT, List.of(attachment("a", 2), attachment("b", 3))));
    }

    @Test
    void zeroAttachmentLimitRejectsAnyAttachment() {
        var limits = new StoreLimits(10, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> limits.check(DOCUMENT, List.of(attachment("a", 0))));
    }

    private static RecordAttachment attachment(String name, int size) {
        return RecordAttachment.builder()
                .name(name)
                .mediaType("application/octet-stream")
                .documentSha256(DOCUMENT.sha256())
                .bytes(new byte[size])
                .build();
    }
}
