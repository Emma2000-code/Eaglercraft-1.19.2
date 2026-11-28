/*
 * Copyright 2015 Alexey Andreev.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.teavm.jso.indexeddb;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.core.JSString;

/**
 * Local replacement for the {@code teavm-jso-apis:0.9.2} copy of this class.
 *
 * <p>The 0.9.2 release annotated {@link #unwrapStringArray(JSObject)} with
 * {@code @JSByRef}, but TeaVM 0.9.2 only accepts by-ref arrays whose component
 * type is a JavaScript class. A {@code String[]} is not, so as soon as the
 * IndexedDB filesystem makes this class reachable, TeaVM aborts the build with
 * "does not return valid array type". This is an upstream 0.9.2 JSO API bug;
 * later upstream releases removed the annotation. The method below is the
 * upstream implementation without {@code @JSByRef}, which is also consistent
 * with {@code IDBObjectStore.getKeyPath()} in the same 0.9.2 jar.
 */
public abstract class IDBIndex implements JSObject, IDBCursorSource {
    @JSProperty
    public abstract String getName();

    @JSProperty("keyPath")
    abstract JSObject getKeyPathImpl();

    public final String[] getKeyPath() {
        JSObject result = getKeyPathImpl();
        if (JSString.isInstance(result)) {
            return new String[] { result.<JSString>cast().stringValue() };
        } else {
            return unwrapStringArray(result);
        }
    }

    @JSBody(params = "obj", script = "return obj;")
    private static native String[] unwrapStringArray(JSObject obj);

    @JSProperty
    public abstract boolean isMultiEntry();

    @JSProperty
    public abstract boolean isUnique();

    public abstract IDBCursorRequest openCursor();

    public abstract IDBCursorRequest openCursor(IDBKeyRange range);

    public abstract IDBCursorRequest openKeyCursor();

    public abstract IDBGetRequest get(JSObject key);

    public abstract IDBGetRequest getKey(JSObject key);

    public abstract IDBCountRequest count(JSObject key);

    public abstract IDBCountRequest count();
}
