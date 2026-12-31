plugins {
  id("java")
}

group = "io.github.jbock-java"

tasks.withType<JavaCompile>().configureEach {
  options.compilerArgs.add("-Xlint:deprecation")
  options.encoding = "UTF-8"
}

java {
  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21
}

repositories {
  mavenCentral()
}

dependencies {
  val swtVersion = "3.136.0"
  val nebulaVersion = "2.8.0"
  val os = System.getProperty("os.name", "").lowercase()
  implementation(files("lib/org.eclipse.nebula.widgets.richtext_1.7.0.202606141240.jar"))
  implementation("org.eclipse.nebula.widgets.nattable:org.eclipse.nebula.widgets.nattable.extension.nebula:$nebulaVersion")
  implementation("org.eclipse.nebula.widgets.nattable:org.eclipse.nebula.widgets.nattable.extension.glazedlists:$nebulaVersion")
  implementation("org.eclipse.nebula.widgets.nattable:org.eclipse.nebula.widgets.nattable.extension.poi:$nebulaVersion")
  implementation(
    if (os.contains("windows")) {
      "org.eclipse.platform:org.eclipse.swt.win32.win32.x86_64:$swtVersion"
    } else if (os.contains("mac")) {
      "org.eclipse.platform:org.eclipse.swt.cocoa.macosx.x86_64:$swtVersion"
    } else {
      "org.eclipse.platform:org.eclipse.swt.gtk.linux.x86_64:$swtVersion"
    }
  )
}
