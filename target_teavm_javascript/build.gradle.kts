import com.resentclient.oss.eaglercraft.build.impl.js
import org.teavm.gradle.api.OptimizationLevel
import org.teavm.gradle.tasks.GenerateJavaScriptTask

buildscript {
	dependencies {
		classpath(files("../src/teavmc-classpath/resources"))
	}
}

plugins {
	id("java")
	id("org.teavm") version "0.9.2"

	id("com.resentclient.oss.eaglercraft.build") version "0.0.0"
}

repositories {
	maven {
		name = "eagler-local"
		url = uri(file("../gradle/local-libs"))
	}
	maven {
		name = "eagler-teavm"
		url = uri("https://eaglercraft-teavm-fork.github.io/maven/")
	}
	maven {
		name = "minecraft-libraries"
		url = uri("https://libraries.minecraft.net/")
	}
	maven {
		url = uri("https://maven.minecraftforge.net/")
	}
	mavenCentral()
	gradlePluginPortal()
}

java {
	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}


val eaglerMainIncludes: List<String> = file("eagler-main-includes.txt")
	.readLines()
	.map { it.trim() }
	.filter { it.isNotEmpty() }


val blaze3dOverrides: List<String> = listOf(
	"com/mojang/blaze3d/platform/InputConstants.java",
	"com/mojang/blaze3d/platform/MacosUtil.java",
	"com/mojang/blaze3d/platform/NativeImage.java"
)

sourceSets {
	named("main") {
		java.srcDirs(
			"../src/game/java",
			"../src/main/java/net/lax1dude/eaglercraft/v1_8/internal/buffer",
			
			"../src/teavm/java",
			
			"../src/teavm-shims/java",
			
			"../src/teavm-blaze3d/java",
			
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
			}
		)

		java.exclude(
			"com/google/common/**",

		
			"net/lax1dude/eaglercraft/v1_8/internal/teavm/EarlyLoadScreen.java",
			"net/lax1dude/eaglercraft/v1_8/internal/teavm/TeaVMEnterBootMenuException.java",
			"net/lax1dude/eaglercraft/v1_8/internal/teavm/TeaVMUpdateThread.java",
			"net/lax1dude/eaglercraft/v1_8/internal/teavm/AdvancedHTMLIFrameElement.java",
			"net/lax1dude/eaglercraft/v1_8/internal/teavm/WebGLBackBuffer.java",
			"net/lax1dude/eaglercraft/v1_8/internal/PlatformVoiceClient.java",
			"net/lax1dude/eaglercraft/v1_8/internal/PlatformWebView.java",
			"net/lax1dude/eaglercraft/v1_8/internal/PlatformUpdateSvc.java",
			"net/lax1dude/eaglercraft/v1_8/internal/PlatformScreenRecord.java",

			
			"net/lax1dude/eaglercraft/v1_8/internal/PlatformWebRTC.java",
			"net/lax1dude/eaglercraft/v1_8/sp/**",

			
			"javax/sound/**",

			
			"net/minecraft/realms/**",
			"net/minecraft/client/Realms32BitWarningStatus.java",
			"net/minecraft/client/gui/screens/multiplayer/Realms32bitWarningScreen.java"
		)

		resources.srcDirs(
			"../src/resources",
			"../src/teavm/resources"
		)
	}
}

val compileAudioShim = tasks.register<JavaCompile>("compileAudioShim") {
	source = fileTree("../src/teavm-audio-shim/java")
	classpath = files()
	destinationDirectory.set(layout.buildDirectory.dir("audio-shim-classes"))
	options.encoding = "UTF-8"
	options.release.set(8)
	options.isFork = false
}

val audioShimJar = tasks.register<Jar>("audioShimJar") {
	from(compileAudioShim)
	archiveFileName.set("teavm-audio-shim.jar")
	destinationDirectory.set(layout.buildDirectory.dir("audio-shim"))
}

dependencies {
	implementation(files(audioShimJar))

	teavm(teavm.libs.jso)
	teavm(teavm.libs.jsoApis)

	compileOnly(platform("org.lwjgl:lwjgl-bom:3.3.6"))
	compileOnly("org.lwjgl:lwjgl-openal")

	compileOnly("org.teavm:teavm-core:0.9.2")

	implementation(libs.jorbis)
	implementation(libs.bundles.common)

	implementation("com.google.guava:guava:31.0.1-jre")
	implementation("com.google.code.gson:gson:2.8.9")
	implementation("com.mojang:brigadier:1.0.18")

	compileOnly("net.sf.jopt-simple:jopt-simple:5.0.4")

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

	implementation("org.slf4j:slf4j-api:1.8.0-beta4")
	implementation("org.apache.logging.log4j:log4j-api:2.17.0")
	implementation("org.apache.logging.log4j:log4j-core:2.17.0")
	implementation("org.apache.logging.log4j:log4j-slf4j18-impl:2.17.0")

	implementation("com.ibm.icu:icu4j:70.1")

	compileOnly("com.github.oshi:oshi-core:5.8.5")
	compileOnly("net.java.dev.jna:jna:5.10.0")
	compileOnly("net.java.dev.jna:jna-platform:5.10.0")

	implementation("commons-io:commons-io:2.11.0")
	implementation("commons-codec:commons-codec:1.15")
	implementation("org.apache.commons:commons-compress:1.21")

	implementation(files(
		"../desktopRuntime/codecjorbis-20101023.jar",
		"../desktopRuntime/soundsystem-20120107.jar"
	))

	compileOnly("org.apache.httpcomponents:httpclient:4.5.13")
	compileOnly("org.apache.httpcomponents:httpcore:4.4.14")
	compileOnly("commons-logging:commons-logging:1.2")
}

val jsFolder = "javascript"
val jsFileName = "classes.js"

teavm.js {
	obfuscated = true
	sourceMap = true
	targetFileName = "../$jsFileName"

	optimization = OptimizationLevel.BALANCED

	
	outOfProcess = true

	
	fastGlobalAnalysis = true


	processMemory = 4096

	entryPointName.set("main")
	mainClass = "net.lax1dude.eaglercraft.v1_8.internal.teavm.MainClass"

	outputDir = file(jsFolder)

	properties = mapOf(
		"java.util.TimeZone.autodetect" to "true"
	)

	debugInformation = false
}

tasks.withType<JavaCompile> {
	if (name == "compileAudioShim") {
		return@withType
	}

	options.encoding = "UTF-8"

	
	options.isFork = false

	options.compilerArgs.addAll(listOf("-Xmaxerrs", "100000"))

	
	source(fileTree("../src/main/java") {
		include(eaglerMainIncludes)
	})

	
	source(fileTree("../src/teavm-stubs/java"))

	source(fileTree("../src/main/java") {
		include(
			"org/json/**/*.java",
			"net/lax1dude/eaglercraft/v1_8/ArrayUtils.java",
			"net/lax1dude/eaglercraft/v1_8/Base64.java",
			"net/lax1dude/eaglercraft/v1_8/BaseNCodec.java",
			"net/lax1dude/eaglercraft/v1_8/ThreadLocalRandom.java",
			"net/lax1dude/eaglercraft/v1_8/log4j/Logger.java",
			"net/lax1dude/eaglercraft/v1_8/netty/**/*.java",
			"net/lax1dude/eaglercraft/v1_8/vector/**/*.java"
		)
	})

	source(fileTree("../src/protocol-game/java") {
		include("net/lax1dude/eaglercraft/v1_8/socket/protocol/**/*.java")
	})

	source(fileTree("../src/protocol-relay/java") {
		include("net/lax1dude/eaglercraft/v1_8/sp/relay/pkt/**/*.java")
	})

	source(fileTree("../src/lwjgl/java") {
		include(
			"com/mojang/blaze3d/**/*.java",
			"com/mojang/math/**/*.java",
			"net/lax1dude/eaglercraft/v1_8/opengl/WorldVertexBufferUploader.java",
			"net/minecraftforge/api/distmarker/**/*.java"
		)

		for (override in blaze3dOverrides) {
			exclude(override)
		}
	})
}

tasks.named<GenerateJavaScriptTask>("generateJavaScript") {
	doLast {
		try {
			var phile = file("$jsFolder/$jsFileName")
			var dest = phile.readText()

			var i = dest
				.substring(
					0,
					dest.indexOf("=\$rt_globals.Symbol('jsoClass');")
				)
				.lastIndexOf("let ")

			dest = dest.substring(0, i) + "var" + dest.substring(i + 3)

			var j = dest.indexOf("function(\$rt_globals,\$rt_exports){")

			dest = dest.substring(
				0,
				j + 34
			) + "\n" +
				file("$jsFolder/ES6ShimScript.txt").readText() +
				"\n" +
				dest.substring(j + 34)

			phile.writeText(dest)
		} catch (ex: Exception) {
			if (!teavm.js.obfuscated.get()) {
				logger.info(
					"Error occured while adding support for old browsers failed!",
					ex
				)

				logger.info(
					"This was probably caused by building with non-obfuscated javascript, " +
					"you can probably safely ignore this!"
				)

				logger.info(
					"If this error persists with obfuscated javascript, report to ayunami2000!"
				)
			} else {
				logger.info(
					"Adding support for old browsers failed!",
					ex
				)

				logger.info(
					"Please contact ayunami2000 and report this!"
				)
			}
		}
	}
}

eaglercraftBuild {
	suites {
		js("main") {
			sourceGeneratorOutput = file("$jsFolder/$jsFileName")
			offlineDownloadTemplate = file("javascript/OfflineDownloadTemplate.txt")

			mainOutput =
				file("$jsFolder/EaglercraftX_1.19.2_Offline_en_US.html")

			internationalOutput =
				file("$jsFolder/EaglercraftX_1.19.2_Offline_International.html")
		}.apply {
			epkSources = file("epk-assets")
			epkOutput = file("$jsFolder/assets.epk")

			languageMetadataInput = file("$jsFolder/lang")
			languageEpkOutput = file("$jsFolder/lang.tmp.epk")

			sourceGeneratorTaskName = "generateJavaScript"
		}
	}
}