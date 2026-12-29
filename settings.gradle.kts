pluginManagement {
    includeBuild("build-logic")
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://devrepo.kakao.com/nexus/content/groups/public/")
        // 네이버 지도 SDK 는 Maven Central 이 아니라 네이버 저장소에만 있다. 이 저장소에서는 네이버 지도 라이브러리만 받는다
        maven("https://repository.map.naver.com/archive/maven") {
            content { includeGroup("com.naver.maps") }
        }
    }
}
rootProject.name = "KIRI ANDROID"
include(":app", ":uikit", ":domain", ":data")
listOf("home", "auth", "onboarding", "detail", "record", "place", "mypage").forEach {
    include(":feature:$it")
}
