import java.util.*

plugins {
	id("java")
}

// The 1.19.2 vanilla assets (shaders, textures, language files, data packs) are
// not checked into src/resources; only the .mcassetsroot markers are present
// there. ForgeGradle already keeps a client-extra.jar for this version in its
// cache, and that jar contains assets/** and data/** but no game classes. Put
// it on the runtime classpath so VanillaPackResources can resolve the real
// vanilla pack instead of finding only the marker files.
fun findMinecraftAssetsJar(): File? {
	val versionRoots = listOf(
		File(gradle.gradleUserHomeDir, "caches/forge_gradle/minecraft_repo/versions"),
		File(System.getProperty("user.home"), ".gradle/caches/forge_gradle/minecraft_repo/versions")
	).distinct()

	return versionRoots.asSequence()
		.filter { it.isDirectory }
		.flatMap { it.walkTopDown() }
		.filter { it.isFile && it.parentFile?.name?.contains("1.19.2") == true }
		.filter { it.name == "client-extra.jar" || it.name == "client.jar" }
		.sortedWith(compareByDescending<File> { it.name == "client-extra.jar" }.thenByDescending { it.length() })
		.firstOrNull()
}

java {
	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
	// The full 1.19.2 source set does not fit in the default 512 MiB javac
	// worker heap. Running javac in the Gradle daemon avoids spawning a second
	// JVM and prevents the worker from being OOM-killed halfway through a
	// compile, which previously left an incomplete build/classes tree.
	options.isFork = false
	options.compilerArgs.addAll(listOf("-Xmaxerrs", "3000"))
	source(fileTree("../src/main/java") {
		include("org/json/**/*.java", "net/lax1dude/eaglercraft/v1_8/EaglerInputStream.java", "net/lax1dude/eaglercraft/v1_8/EaglerOutputStream.java", "net/lax1dude/eaglercraft/v1_8/EaglercraftRandom.java", "net/lax1dude/eaglercraft/v1_8/EaglercraftUUID.java", "net/lax1dude/eaglercraft/v1_8/JDKBackports.java", "net/lax1dude/eaglercraft/v1_8/Filesystem.java", "net/lax1dude/eaglercraft/v1_8/crypto/GeneralDigest.java", "net/lax1dude/eaglercraft/v1_8/crypto/MD5Digest.java", "net/lax1dude/eaglercraft/v1_8/internal/AbstractWebSocketClient.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumEaglerConnectionState.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumPlatformANGLE.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumPlatformAgent.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumPlatformOS.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumPlatformType.java", "net/lax1dude/eaglercraft/v1_8/internal/IClientConfigAdapter.java", "net/lax1dude/eaglercraft/v1_8/internal/IClientConfigAdapterHooks.java", "net/lax1dude/eaglercraft/v1_8/internal/IWebSocketClient.java", "net/lax1dude/eaglercraft/v1_8/internal/IWebSocketFrame.java", "net/lax1dude/eaglercraft/v1_8/internal/I*GL.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumWebViewContentMode.java", "net/lax1dude/eaglercraft/v1_8/internal/IEaglerFilesystem.java", "net/lax1dude/eaglercraft/v1_8/internal/IPCPacketData.java", "net/lax1dude/eaglercraft/v1_8/internal/RamdiskFilesystemImpl.java", "net/lax1dude/eaglercraft/v1_8/internal/VFSFilenameIterator.java", "net/lax1dude/eaglercraft/v1_8/internal/VFSFilenameIteratorNonRecursive.java", "net/lax1dude/eaglercraft/v1_8/internal/WebViewOptions.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/EaglerFileSystemException.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFSIterator2.java", "net/lax1dude/eaglercraft/v1_8/log4j/LogManager.java", "net/lax1dude/eaglercraft/v1_8/log4j/Level.java", "net/lax1dude/eaglercraft/v1_8/log4j/ILogRedirector.java", "net/lax1dude/eaglercraft/v1_8/opengl/RealOpenGLEnums.java", "net/lax1dude/eaglercraft/v1_8/opengl/VertexFormat.java", "net/lax1dude/eaglercraft/v1_8/opengl/WorldRenderer.java", "net/lax1dude/eaglercraft/v1_8/opengl/ImageData.java", "net/lax1dude/eaglercraft/v1_8/vector/**/*.java", "net/lax1dude/eaglercraft/v1_8/sp/lan/LANPeerEvent.java", "net/lax1dude/eaglercraft/v1_8/sp/relay/RelayEntry.java", "net/lax1dude/eaglercraft/v1_8/sp/server/IWASMCrashCallback.java", "net/lax1dude/eaglercraft/v1_8/HString.java", "net/lax1dude/eaglercraft/v1_8/EagUtils.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumCursorType.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumFireKeyboardEvent.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumFireMouseEvent.java", "net/lax1dude/eaglercraft/v1_8/internal/EnumTouchEvent.java", "net/lax1dude/eaglercraft/v1_8/internal/FileChooserResult.java", "net/lax1dude/eaglercraft/v1_8/internal/GamepadConstants.java", "net/lax1dude/eaglercraft/v1_8/internal/KeyboardConstants.java", "net/lax1dude/eaglercraft/v1_8/internal/IAudioCacheLoader.java", "net/lax1dude/eaglercraft/v1_8/internal/IAudioHandle.java", "net/lax1dude/eaglercraft/v1_8/internal/IAudioResource.java", "net/lax1dude/eaglercraft/v1_8/internal/PlatformIncompatibleException.java", "net/lax1dude/eaglercraft/v1_8/internal/RuntimeInitializationFailureException.java", "net/lax1dude/eaglercraft/v1_8/internal/ScreenRecordParameters.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFile2.java", "net/lax1dude/eaglercraft/v1_8/recording/EnumScreenRecordingCodec.java", "net/lax1dude/eaglercraft/v1_8/voice/EnumVoiceChannelReadyState.java", "net/lax1dude/eaglercraft/v1_8/HFormatter.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFileInputStream.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFileOutputStream.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFSFilenameIteratorImpl.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFSListFilenamesIteratorImpl.java", "net/lax1dude/eaglercraft/v1_8/internal/vfs2/VFSListFilesIteratorImpl.java")
	})
	source(fileTree("../src/main/java") {
		include(
			"net/lax1dude/eaglercraft/v1_8/webview/PermissionsCache.java",
			"net/lax1dude/eaglercraft/v1_8/webview/WebViewOverlayController.java",
			"net/lax1dude/eaglercraft/v1_8/EaglerZLIB.java",
			"net/lax1dude/eaglercraft/v1_8/EaglercraftVersion.java",
			"net/lax1dude/eaglercraft/v1_8/IOUtils.java",
			"net/lax1dude/eaglercraft/v1_8/crypto/SHA256Digest.java",
			"net/lax1dude/eaglercraft/v1_8/update/CertificateInvalidException.java",
			"net/lax1dude/eaglercraft/v1_8/update/UpdateCertificate.java",
			"net/lax1dude/eaglercraft/v1_8/update/UpdateDataObj.java",
			"net/lax1dude/eaglercraft/v1_8/update/UpdateProgressStruct.java",
			"net/lax1dude/eaglercraft/v1_8/update/UpdateResultObj.java")
	})
	source(fileTree("../src/protocol-game/java") {
		include("net/lax1dude/eaglercraft/v1_8/socket/protocol/**/*.java")
	})
}

sourceSets {
	named("main") {
		java.srcDirs(
			"../src/game/java",
			"../src/main/java/net/lax1dude/eaglercraft/v1_8/internal/buffer",
			fileTree("../src/platform-api/java") {
				exclude(
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformApplication.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformAssets.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformAudio.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformFilesystem.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformInput.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformNetworking.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformOpenGL.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformRuntime.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformScreenRecord.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformUpdateSvc.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformVoiceClient.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformWebRTC.java",
					"net/lax1dude/eaglercraft/v1_8/internal/PlatformWebView.java",
					"net/lax1dude/eaglercraft/v1_8/sp/internal/ClientPlatformSingleplayer.java",
					"net/lax1dude/eaglercraft/v1_8/sp/server/internal/ServerPlatformSingleplayer.java"
				)
			},
			"../src/lwjgl/java"
		)
		resources.srcDirs("../src/resources")
		java.exclude(
			"net/lax1dude/eaglercraft/v1_8/sp/server/internal/lwjgl/DesktopIntegratedServer.java",
			"net/minecraft/realms/**",
			"net/minecraft/client/Realms32BitWarningStatus.java",
			"net/minecraft/client/gui/screens/multiplayer/Realms32bitWarningScreen.java"
		)
	}
}

configurations.all {
	// Keep the SLF4J API at the same 1.8.0-beta4 level that Minecraft 1.19.2
	// and log4j-slf4j18-impl 2.17.0 were built against. Transitive dependencies
	// (Java-WebSocket/webrtc) otherwise upgrade slf4j-api to 2.0.x, whose
	// SLF4JServiceProvider.getRequestedApiVersion() method does not exist in the
	// 1.8 provider shipped by log4j-slf4j18-impl.
	resolutionStrategy.force("org.slf4j:slf4j-api:1.8.0-beta4")
}

dependencies {
	implementation(libs.bundles.common)
	implementation("com.google.guava:guava:31.0.1-jre")
	implementation("com.google.code.gson:gson:2.8.9")
	implementation("com.mojang:brigadier:1.0.18")
	implementation("com.mojang:datafixerupper:5.0.28")
	implementation("com.mojang:authlib:3.11.49")
	implementation("com.mojang:logging:1.0.0")
	implementation("com.mojang:blocklist:1.0.10")
	implementation("com.mojang:patchy:2.2.10")
	implementation("com.mojang:javabridge:1.2.24")
	implementation("com.mojang:text2speech:1.16.7")
	implementation("it.unimi.dsi:fastutil:8.5.6")
	implementation("io.netty:netty-transport:4.1.77.Final")
	implementation("io.netty:netty-handler:4.1.77.Final")
	implementation("io.netty:netty-codec:4.1.77.Final")
	compileOnly("io.netty:netty-transport-native-epoll:4.1.77.Final:linux-x86_64")
	compileOnly("org.jetbrains:annotations:23.0.0")
	implementation("org.apache.logging.log4j:log4j-api:2.17.0")
	implementation("org.apache.logging.log4j:log4j-core:2.17.0")
	implementation("org.apache.logging.log4j:log4j-slf4j18-impl:2.17.0")
	implementation("org.slf4j:slf4j-api:1.8.0-beta4")
	implementation("net.sf.jopt-simple:jopt-simple:5.0.4")
	implementation("com.ibm.icu:icu4j:70.1")
	implementation("com.github.oshi:oshi-core:5.8.5")
	implementation("net.java.dev.jna:jna:5.10.0")
	implementation("net.java.dev.jna:jna-platform:5.10.0")
	implementation("commons-io:commons-io:2.11.0")
	implementation("commons-codec:commons-codec:1.15")
	implementation("org.apache.commons:commons-compress:1.21")
	implementation("org.apache.httpcomponents:httpclient:4.5.13")
	implementation("org.apache.httpcomponents:httpcore:4.4.14")
	implementation("commons-logging:commons-logging:1.2")
	implementation(platform("org.lwjgl:lwjgl-bom:3.3.6"))
	implementation("org.lwjgl:lwjgl")
	implementation("org.lwjgl:lwjgl-egl")
	implementation("org.lwjgl:lwjgl-glfw")
	implementation("org.lwjgl:lwjgl-jemalloc")
	implementation("org.lwjgl:lwjgl-openal")
	implementation("org.lwjgl:lwjgl-opengl")
	implementation("org.lwjgl:lwjgl-opengles")
	implementation("org.lwjgl:lwjgl-stb")
	implementation("org.lwjgl:lwjgl-tinyfd")
	implementation("org.java-websocket:Java-WebSocket:1.6.0")
	implementation("dev.onvoid.webrtc:webrtc-java:0.10.0")
	implementation(
		files(
			"../desktopRuntime/codecjorbis-20101023.jar",
			"../desktopRuntime/codecwav-20101023.jar",
			"../desktopRuntime/soundsystem-20120107.jar",
			"../desktopRuntime/UnsafeMemcpy.jar"
		)
	)
}

val minecraftAssetsJar = findMinecraftAssetsJar()
if (minecraftAssetsJar != null) {
	if (minecraftAssetsJar.name == "client-extra.jar") {
		dependencies {
			runtimeOnly(files(minecraftAssetsJar))
		}
	} else {
		// Fall back to extracting only the resource trees when the cache only
		// has the full client jar (which also contains game classes).
		tasks.named<ProcessResources>("processResources") {
			duplicatesStrategy = DuplicatesStrategy.INCLUDE
			from(zipTree(minecraftAssetsJar)) {
				include("assets/**", "data/**")
			}
		}
	}
} else {
	logger.warn("Minecraft 1.19.2 asset jar not found; the runtime will have no vanilla assets")
}

// The 1.19.2 client jar does not ship the launcher window icons; they normally
// live in the launcher's asset index. Minecraft looks them up through the
// vanilla pack as /assets/minecraft/icons/icon_16x16.png and icon_32x32.png, so
// republish the icons the desktop runtime already bundles at its root.
tasks.named<ProcessResources>("processResources") {
	val icons = listOf("icon16.png" to "icons/icon_16x16.png", "icon32.png" to "icons/icon_32x32.png")
	for ((source, target) in icons) {
		val iconFile = file("../desktopRuntime/$source")
		if (iconFile.exists()) {
			from(iconFile) {
				into("assets/minecraft")
				rename { target }
			}
		}
	}
}

repositories {
	maven {
		url = uri("https://libraries.minecraft.net")
	}
}

tasks.register("printRuntimeClasspath") {
	doLast {
		println(sourceSets["main"].runtimeClasspath.asPath)
	}
}

tasks.register<JavaExec>("eaglercraftDebugRuntime") {
	group = "desktopruntime"
	description = "Runs the desktop runtime"
	javaLauncher = javaToolchains.launcherFor {
		languageVersion = JavaLanguageVersion.of(17)
	}
	classpath += sourceSets["main"].runtimeClasspath

	val daArgs: MutableList<String> = mutableListOf(
		"-Xmx1G",
		"-Xms1G"
	)

	if (System.getProperty("os.name").lowercase(Locale.getDefault()).contains("mac")) {
		daArgs += "-XstartOnFirstThread"
	}

	jvmArgs = daArgs

	workingDir = file("../desktopRuntime")
	systemProperties = mapOf(
		"java.library.path" to workingDir.absolutePath
	)

	environment("LD_LIBRARY_PATH", workingDir.absolutePath)
	environment("__GL_THREADED_OPTIMIZATIONS", "0") // Hurts performance, fixes Nvidia crash on Linux

	mainClass = "net.lax1dude.eaglercraft.v1_8.internal.lwjgl.MainClass"
	args(
		"hide-renderdoc",
		"--username", "Player",
		"--accessToken", "0",
		"--version", "1.19.2-eagler-debug",
		"--versionType", "eaglercraft-debug",
		"--gameDir", workingDir.absolutePath
	)
}
