import kotlinx.validation.KotlinApiBuildTask
import kotlinx.validation.KotlinApiCompareTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.detekt)
    alias(libs.plugins.binary.compatibility.validator)
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktech.maven.publish)
}

android {
    namespace = "io.github.aksx73.countrycodepicker.compose"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        warningsAsErrors = false
        abortOnError = true
    }
}

kotlin {
    explicitApi()
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

detekt {
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}

val bcvRuntimeClasspath =
    configurations.create("bcvRuntimeClasspath") {
        isCanBeConsumed = false
        isCanBeResolved = true
    }
val apiOutputFile = layout.buildDirectory.file("api/${project.name}.api")
val apiSourceFile = layout.projectDirectory.file("api/${project.name}.api")
val apiBuild =
    tasks.register<KotlinApiBuildTask>("apiBuild") {
        group = "verification"
        description = "Builds the public binary API dump for ${project.name} (release)."
        outputApiFile.set(apiOutputFile)
        runtimeClasspath.from(bcvRuntimeClasspath)
        ignoredClasses.addAll(
            "**.R",
            "**.R\$*",
            "**.BuildConfig",
        )
    }
afterEvaluate {
    val releaseCompileJar = tasks.named("bundleLibCompileToJarRelease")
    apiBuild.configure {
        dependsOn(releaseCompileJar)
        inputJar.set(layout.file(releaseCompileJar.map { it.outputs.files.singleFile }))
        inputDependencies.from(
            configurations.named("releaseCompileClasspath").map { config ->
                config.incoming
                    .artifactView {
                        attributes.attribute(Attribute.of("artifactType", String::class.java), "android-classes-jar")
                        isLenient = true
                    }.files
            },
        )
    }
}
tasks.register<Copy>("apiDump") {
    group = "verification"
    description = "Writes the public binary API dump for ${project.name} to api/${project.name}.api."
    dependsOn(apiBuild)
    from(apiOutputFile)
    into(layout.projectDirectory.dir("api"))
}
tasks.register<KotlinApiCompareTask>("apiCheck") {
    group = "verification"
    description = "Checks that the public binary API of ${project.name} matches api/${project.name}.api."
    dependsOn(apiBuild)
    projectApiFile.set(apiSourceFile)
    generatedApiFile.set(apiOutputFile)
}

mavenPublishing {
    publishToMavenCentral()
    val hasSigningKey =
        project.hasProperty("signingInMemoryKey") ||
            project.hasProperty("signing.keyId") ||
            !System.getenv("ORG_GRADLE_PROJECT_signingInMemoryKey").isNullOrBlank()
    if (hasSigningKey) {
        signAllPublications()
    }
    coordinates(
        groupId = property("GROUP").toString(),
        artifactId = "countrypicker-compose",
        version = property("VERSION_NAME").toString(),
    )
    pom {
        name.set("Compose Country Code Picker Compose")
        description.set(property("POM_DESCRIPTION").toString())
        inceptionYear.set(property("POM_INCEPTION_YEAR").toString())
        url.set(property("POM_URL").toString())
        licenses {
            license {
                name.set(property("POM_LICENSE_NAME").toString())
                url.set(property("POM_LICENSE_URL").toString())
                distribution.set(property("POM_LICENSE_DIST").toString())
            }
        }
        developers {
            developer {
                id.set(property("POM_DEVELOPER_ID").toString())
                name.set(property("POM_DEVELOPER_NAME").toString())
                url.set(property("POM_DEVELOPER_URL").toString())
            }
        }
        scm {
            url.set(property("POM_SCM_URL").toString())
            connection.set(property("POM_SCM_CONNECTION").toString())
            developerConnection.set(property("POM_SCM_DEV_CONNECTION").toString())
        }
    }
}

dependencies {
    api(project(":countrypicker-core"))
    add(bcvRuntimeClasspath.name, "org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
