plugins { id("net.fabricmc.fabric-loom"); kotlin("jvm") }
version="1.0.0"
group="dev.solyanka"
repositories { mavenCentral(); maven("https://api.modrinth.com/maven") }
dependencies {
 minecraft("com.mojang:minecraft:26.3")
 implementation("net.fabricmc:fabric-loader:0.20.1")
 implementation("net.fabricmc.fabric-api:fabric-api:0.167.0+26.3")
 implementation("net.fabricmc:fabric-language-kotlin:1.14.2+kotlin.2.4.21")
 implementation("maven.modrinth:odin:0.4.1")
 testImplementation(kotlin("test-junit5"))
 testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }
kotlin { jvmToolchain(25) }
tasks.test { useJUnitPlatform() }
tasks.jar { from("../LICENSE") }
