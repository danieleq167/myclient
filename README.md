# MyClient (Fabric 1.21.11, Java 21)

## Build
1. Zainstaluj JDK 21 i Gradle 9.2+ (albo otwórz folder w IntelliJ IDEA - sam pobierze Gradle).
2. W folderze projektu raz uruchom:  gradle wrapper --gradle-version 9.2.1
3. Zbuduj:  ./gradlew build        (Windows: gradlew.bat build)
4. Gotowy mod: build/libs/myclient-1.0.0.jar  -> wrzuć do folderu mods (razem z Fabric API).

Test w grze bez budowania: ./gradlew runClient

## Użycie
Prawy Shift = otwiera/zamyka ClickGUI. Lewy klik na module = włącz/wyłącz.
