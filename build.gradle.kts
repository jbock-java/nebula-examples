import org.apache.tools.ant.taskdefs.condition.Os;

plugins {
  id("java")
}

group = "io.github.jbock-java"

tasks.withType<JavaCompile>().configureEach {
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
  val swtVersion = "3.135.0"
  val nebulaVersion = "2.8.0"
  val oep = "org.eclipse.platform"
  implementation(files("lib/org.eclipse.nebula.widgets.richtext_1.7.0.202606141240.jar"))
  implementation("org.eclipse.nebula.widgets.nattable:org.eclipse.nebula.widgets.nattable.extension.nebula:$nebulaVersion") {
    //https://stackoverflow.com/questions/62057321/using-swt-in-gradle-could-not-resolve-all-dependencies
    exclude($$"org.eclipse.platform:org.eclipse.swt.${osgi.platform}")
  }
  implementation("org.eclipse.nebula.widgets.nattable:org.eclipse.nebula.widgets.nattable.extension.glazedlists:$nebulaVersion") {
    exclude($$"org.eclipse.platform:org.eclipse.swt.${osgi.platform}")
  }
  implementation("org.eclipse.nebula.widgets.nattable:org.eclipse.nebula.widgets.nattable.extension.poi:$nebulaVersion") {
    exclude($$"org.eclipse.platform:org.eclipse.swt.${osgi.platform}")
  }
  implementation(
    if (Os.isFamily(Os.FAMILY_WINDOWS)) {
      "$oep:org.eclipse.swt.win32.win32.x86_64:$swtVersion"
    } else if (Os.isFamily(Os.FAMILY_MAC)) {
      "$oep:org.eclipse.swt.cocoa.macosx.x86_64:$swtVersion"
    } else {
      "$oep:org.eclipse.swt.gtk.linux.x86_64:$swtVersion"
    }
  )
}
