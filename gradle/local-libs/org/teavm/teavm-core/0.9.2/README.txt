Patched teavm-core 0.9.2
========================

This JAR is an unmodified copy of org.teavm:teavm-core:0.9.2 from Maven
Central with one class replaced:

    org/teavm/model/util/AsyncMethodFinder.class

Upstream 0.9.2 walks the call graph recursively in AsyncMethodFinder.add().
The Minecraft 1.19.2 call graph is deep enough to overflow the TeaVM daemon's
Java stack, producing java.lang.StackOverflowError during global analysis.
The replacement class keeps the same visited-set semantics but traverses the
pending CallStack entries iteratively with an ArrayDeque, so call-graph depth
no longer consumes Java stack frames. The patched source is kept at:

    gradle/local-libs/org/teavm/teavm-core/0.9.2/AsyncMethodFinder.java

To regenerate:

  1. javac AsyncMethodFinder.java with teavm-core:0.9.2, teavm-interop:0.9.2
     and teavm-classlib:0.9.2 on the classpath, targeting Java 17.
  2. unpack the upstream teavm-core-0.9.2.jar, overwrite AsyncMethodFinder.class
     and its nested classes with the freshly compiled ones, and re-pack as
     teavm-core-0.9.2.jar.
  3. leave the Maven POM in place so Gradle resolves this local copy first.
