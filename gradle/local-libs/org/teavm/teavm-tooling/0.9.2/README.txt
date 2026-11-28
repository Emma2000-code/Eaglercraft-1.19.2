Patched teavm-tooling 0.9.2
===========================

This JAR is an unmodified copy of org.teavm:teavm-tooling:0.9.2 from Maven
Central with one class replaced:

    org/teavm/tooling/daemon/BuildDaemon.class

Upstream 0.9.2 always puts the full call graph into RemoteBuildResponse after
a successful build. TeaVM sends that response back to Gradle over RMI. For the
Minecraft 1.19.2 build the call graph is large enough that RMI serialization
exhausts the daemon heap (OutOfMemoryError: Java heap space in
DataOutputStream.writeUTF), even though JavaScript generation itself succeeded.
The replacement class still sends the call graph when there are problems to
render, but omits it when both problem lists are empty. The patched source is
kept at:

    gradle/local-libs/org/teavm/teavm-tooling/0.9.2/BuildDaemon.java

The source uses org.teavm.apachecommons.io imports because the published 0.9.2
JAR is built with relocated commons-io packages.

To regenerate:

  1. javac BuildDaemon.java with the published teavm-tooling-0.9.2.jar and the
     other TeaVM 0.9.2 jars on the classpath, targeting Java 17.
  2. unpack the upstream teavm-tooling-0.9.2.jar, overwrite BuildDaemon.class
     and its nested classes with the freshly compiled ones, and re-pack as
     teavm-tooling-0.9.2.jar.
  3. leave the Maven POM in place so Gradle resolves this local copy first.
