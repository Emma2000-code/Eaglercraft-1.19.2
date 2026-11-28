import java.io.File

pluginManagement {
	repositories {
		maven {
			name = "eagler-local"
			url = uri(File(settingsDir, "gradle/local-libs"))
		}
		gradlePluginPortal()
		maven {
			name = "eagler-teavm"
			url = uri("https://eaglercraft-teavm-fork.github.io/maven/")
		}
		mavenCentral()
	}

	resolutionStrategy {
		eachPlugin {
			if (requested.id.id == "com.resentclient.oss.eaglercraft.build") {
				useModule("com.resentclient.oss.eaglercraft.build:plugin:0.0.0")
			}
		}
	}
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
	repositories {
		maven {
			name = "eagler-local"
			url = uri(File(settingsDir, "gradle/local-libs"))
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
			name = "minecraftforge"
			url = uri("https://maven.minecraftforge.net/")
		}
		mavenCentral()
		gradlePluginPortal()
	}
}

rootProject.name = "eaglercraft-workspace"

include("target_lwjgl_desktop")

val requestedTasks = gradle.startParameter.taskNames.joinToString(" ")
if (requestedTasks.contains("target_teavm_javascript") || requestedTasks.contains("target_teavm_wasm_gc")) {
	include("target_teavm_javascript")
	include("target_teavm_wasm_gc")
}
