/*
 *  Copyright 2022 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.jboss.hal.ballroom.form;

import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MapMappingTest {

    private static final String KEY = "key";
    private static final String VALUE = "VALUE";
    private static final String KEY_VALUE = KEY + "=" + VALUE;
    private static final String SPECIAL_VALUE = "value-with-special-characters-like.-:-@-;-=-?-!-#-$-%-&-[-]";
    private static final String KEY_SPECIAL_VALUE = KEY + "=" + SPECIAL_VALUE;

    // HAL-1909: base64 encoded values contain '+' and '/'
    private static final String BASE64_VALUE = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8A+Mj/kwQ==";
    // HAL-1917: java.text.MessageFormat tokens contain '{' and '}'
    private static final String MESSAGE_FORMAT_VALUE = "<span class='hx_errorMsg'>{0}</span>";
    // WFLY-18730: Angus Mail property lists are separated by spaces
    private static final String SPACE_SEPARATED_VALUE = "LOGIN PLAIN DIGEST-MD5 NTLM";
    // WFLY-18730: Angus Mail property lists are separated by commas
    private static final String COMMA_SEPARATED_VALUE = "SUCCESS,FAILURE,DELAY";

    private PropertiesItem.MapMapping mapping;

    @Before
    public void setUp() {
        mapping = new PropertiesItem.MapMapping();
    }

    @Test
    public void parseSimple() {
        Map<String, String> map = mapping.parseTag(KEY_VALUE);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(VALUE, map.get(KEY));
    }

    @Test
    public void parseSpecial() {
        Map<String, String> map = mapping.parseTag(KEY_SPECIAL_VALUE);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(SPECIAL_VALUE, map.get(KEY));
    }

    @Test
    public void validateNull() {
        assertFalse(mapping.validator().validate(null));
    }

    @Test
    public void validateEmpty() {
        assertFalse(mapping.validator().validate(""));
    }

    @Test
    public void validateBlank() {
        assertFalse(mapping.validator().validate("    "));
    }

    @Test
    public void validateSimple() {
        assertTrue(mapping.validator().validate(KEY_VALUE));
    }

    @Test
    public void validateSpecial() {
        assertTrue(mapping.validator().validate(KEY_SPECIAL_VALUE));
    }

    @Test
    public void validateBase64() {
        assertTrue(mapping.validator().validate(KEY + "=" + BASE64_VALUE));
    }

    @Test
    public void validateMessageFormat() {
        assertTrue(mapping.validator().validate(KEY + "=" + MESSAGE_FORMAT_VALUE));
    }

    @Test
    public void validateSpaceSeparated() {
        assertTrue(mapping.validator().validate(KEY + "=" + SPACE_SEPARATED_VALUE));
    }

    @Test
    public void validateCommaSeparated() {
        assertTrue(mapping.validator().validate(KEY + "=" + COMMA_SEPARATED_VALUE));
    }

    @Test
    public void validateNewlineInValue() {
        assertFalse(mapping.validator().validate(KEY + "=before\nafter"));
    }

    @Test
    public void validateMissingEquals() {
        assertFalse(mapping.validator().validate("no-equals-sign"));
    }

    @Test
    public void validateMissingKey() {
        assertFalse(mapping.validator().validate("=" + VALUE));
    }

    @Test
    public void validateMissingValue() {
        assertFalse(mapping.validator().validate(KEY + "="));
    }

    @Test
    public void parseBase64() {
        Map<String, String> map = mapping.parseTag(KEY + "=" + BASE64_VALUE);
        assertEquals(1, map.size());
        assertEquals(BASE64_VALUE, map.get(KEY));
    }

    @Test
    public void parseMessageFormat() {
        Map<String, String> map = mapping.parseTag(KEY + "=" + MESSAGE_FORMAT_VALUE);
        assertEquals(1, map.size());
        assertEquals(MESSAGE_FORMAT_VALUE, map.get(KEY));
    }

    /** The value is split at the first '=', so an '=' may appear in the value. */
    @Test
    public void parseEqualsInValue() {
        Map<String, String> map = mapping.parseTag(KEY + "=a=b");
        assertEquals(1, map.size());
        assertEquals("a=b", map.get(KEY));
    }
}