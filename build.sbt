name := "media-monkey"

lazy val `media-monkey` = (project in file(".")).enablePlugins(PlayScala)

scalaVersion := "2.13.18"

libraryDependencies += guice
libraryDependencies += ws

libraryDependencies += "org.apache.tika" % "tika-core" % "2.9.4" exclude("org.slf4j", "slf4j-api")
libraryDependencies += "org.apache.tika" % "tika-parsers-standard-package" % "2.9.4" exclude("org.slf4j", "jcl-over-slf4j") exclude("org.slf4j", "slf4j-api")
libraryDependencies += "com.fasterxml.jackson.datatype" % "jackson-datatype-jsr310" % "2.19.0"
libraryDependencies += "com.fasterxml.jackson.datatype" % "jackson-datatype-jdk8" % "2.19.0"
libraryDependencies += "com.fasterxml.jackson.datatype" % "jackson-datatype-joda" % "2.19.0"
libraryDependencies += "com.fasterxml.jackson.dataformat" % "jackson-dataformat-cbor" % "2.19.0"
libraryDependencies += "com.fasterxml.jackson.module" % "jackson-module-parameter-names" % "2.19.0"
libraryDependencies += "com.fasterxml.jackson.module" %% "jackson-module-scala" % "2.19.0"
libraryDependencies += "org.apache.logging.log4j" % "log4j-to-jul" % "2.24.3"
libraryDependencies += "app.photofox.vips-ffm" % "vips-ffm-core" % "1.9.8"
libraryDependencies += "commons-io" % "commons-io" % "2.5"
libraryDependencies += "io.micrometer" % "micrometer-registry-prometheus" % "1.15.0"
libraryDependencies += "io.prometheus" % "prometheus-metrics-exporter-httpserver" % "1.3.8"

// test deps
libraryDependencies ++= Seq(
  specs2 % Test,
  "org.scalatestplus.play" %% "scalatestplus-play" % "4.0.3" % Test,
  "org.scalamock"          %% "scalamock"          % "5.1.0" % Test
)

javaOptions in Universal ++= Seq(
  // -J params will be added as jvm parameters
  // This value dictates the maximum memory value.
  // The corresponding value needs to be changed in the hosting environment, i.e. GCP.
  "-J-XX:+PrintFlagsFinal",
  "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005",
  "-J-XX:MaxRAMPercentage=75"
)

enablePlugins(GitVersioning)

PlayKeys.devSettings := Seq("play.server.http.port" -> "9010")

enablePlugins(DockerPlugin)
import com.typesafe.sbt.packager.docker._
dockerBaseImage := "archlinux/archlinux@sha256:673b45ad77bdadd4e6a628fcfb023f079a4c54ea03b9fbcad59f461f7a3771a2"
dockerRepository := Option("eu.gcr.io/contribly-dev")
dockerCommands ++= Seq(
    Cmd("USER", "root"),
    Cmd("RUN", "pacman", "-Syu", "--noconfirm"),
    Cmd("RUN", "pacman", "-S", "--noconfirm", "jre25-openjdk-headless=25.0.5.1.u2-1", "imagemagick", "ffmpeg", "mediainfo", "perl-image-exiftool", "extra/libwebp", "libvips=8.19.0-1"),
    Cmd("RUN", "ln", "-s", "/usr/bin/vendor_perl/exiftool", "/usr/bin/exiftool")
)