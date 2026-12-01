plugins { application }

repositories { mavenCentral() }

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // The README's Gradle lines go here.
}

application { mainClass = "Main" }
