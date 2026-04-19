plugins {
	alias(libs.plugins.fabric.loom)
	alias(libs.plugins.mod.publish)
	alias(libs.plugins.spotless)
	`maven-publish`
	checkstyle
}

val mod_version: String by properties
val maven_group: String by properties

version = mod_version
group = maven_group

repositories {
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("fabric-fluid-api-v2") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
}

dependencies {
	annotationProcessor(libs.pig)

	// To change the versions see the gradle.properties file
	minecraft(libs.minecraft)
	
	implementation(libs.fabric.loader)

	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation(libs.fabric.api)
	
}

tasks.processResources {
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
	inputs.property("projectName", project.name)

	from("LICENSE") {
		rename { "${it}_${project.name}" }
	}
}

checkstyle {
	configFile = file("${rootProject.projectDir}/checkstyle.xml")
}

publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	repositories {
		maven {
			name = "Sylv"
			url = uri("https://maven.sylv.gay/releases/")
			credentials {
				username = System.getenv("MAVEN_USERNAME")
				password = System.getenv("MAVEN_PASSWORD")
			}
		}
	}
}

fun RepositoryHandler.forMaven(
	groups: List<String?>? = null,
	modules: List<String?>? = null,
	inner: Action<MavenArtifactRepository>
) {
	exclusiveContent {
		forRepository {
			maven(inner)
		}

		filter {
			if (groups != null) {
				for ((i, element) in groups.withIndex()) {
					val group = element
					val module = modules?.get(i)

					if (group != null) {
						if (module != null) {
							includeModule(group, module)
						} else {
							includeGroup(group)
						}
					}
				}
			}
		}
	}
}

fun <T : ExternalDependency> RepositoryHandler.forGroup(vararg dependencies: Provider<T>, inner: Action<MavenArtifactRepository>) {
	val modules = dependencies.map { it.get().module }
	forMaven(
		groups = modules.map { it.group },
		inner = inner
	)
}

fun <T : ExternalDependency> RepositoryHandler.forModule(vararg dependencies: Provider<T>, inner: Action<MavenArtifactRepository>) {
	val modules = dependencies.map { it.get().module }
	forMaven(
		groups = modules.map { it.group },
		modules = modules.map { it.name },
		inner = inner
	)
}

/**
 * implementationInclude for modern Gradle
 */
fun DependencyHandler.implementationInclude(dependencyNotation: Any): Dependency? {
	val a = implementation(dependencyNotation)
	val b = include(dependencyNotation)
	if (a != b) throw AssertionError()
	return a
}

fun DependencyHandler.apiInclude(dependencyNotation: Any): Dependency? {
	val a = api(dependencyNotation)
	val b = include(dependencyNotation)
	if (a != b) throw AssertionError()
	return a
}
