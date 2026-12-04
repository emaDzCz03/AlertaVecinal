CAMBIOS DE GRADLE: Firebase -> Supabase + Hilt + KSP
====================================================

1. Descomprime este zip en la raíz del proyecto (donde está settings.gradle.kts)
   y acepta sobrescribir los archivos.

2. Revisa que local.properties tenga (sin comillas):
     SUPABASE_URL=https://tu-proyecto.supabase.co
     SUPABASE_PUBLISHABLE_KEY=sb_publishable_...

3. Borra localmente el archivo de Firebase, ya no se usa:
     del app\google-services.json

4. En Android Studio: File -> Sync Project with Gradle Files.

5. Compila y ejecuta las pruebas:
     .\gradlew.bat test
   (o desde el panel Gradle: verification -> test)

6. Si Gradle pide un minSdk mayor a 24, cambia minSdk a 26 en
   app/build.gradle.kts. Es el mínimo que documenta Supabase para su SDK.

7. Commit:
     git add gradle/libs.versions.toml build.gradle.kts app/build.gradle.kts
     git commit -m "chore(build): replace Firebase with Supabase, add Ktor, Hilt and KSP"

8. Borra este archivo README_CAMBIOS_GRADLE.txt después de leerlo (no lo subas).
