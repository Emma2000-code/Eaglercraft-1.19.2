Patched teavm-jso-apis 0.9.2
============================

This JAR is an unmodified copy of org.teavm:teavm-jso-apis:0.9.2 from Maven
Central with one class replaced:

    org/teavm/jso/indexeddb/IDBIndex.class

Upstream 0.9.2 annotated IDBIndex.unwrapStringArray(JSObject) with @JSByRef
while returning String[]. TeaVM 0.9.2 rejects that annotation ("does not
return valid array type"). The replacement class is the upstream 0.9.2
implementation without @JSByRef (the same fix upstream applied later), with
source kept at:

    src/teavm/java/org/teavm/jso/indexeddb/IDBIndex.java

To regenerate:

 1. javac the source file above with teavm-jso-apis:0.9.2 + teavm-jso:0.9.2
    on the classpath, targeting Java 17.
 2. unpack the upstream teavm-jso-apis-0.9.2.jar, overwrite the IDBIndex.class
    with the freshly compiled one, and re-pack as teavm-jso-apis-0.9.2.jar.
 3. leave the Maven POM in place so Gradle resolves this local copy first.
