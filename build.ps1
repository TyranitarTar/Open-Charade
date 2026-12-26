$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
$jdk=(Get-ChildItem .tools/jdk* -Directory | Select-Object -First 1).FullName
$bt=(Resolve-Path .tools/android-15).Path
$api=(Resolve-Path .tools/android-35/android.jar).Path
$env:JAVA_HOME=$jdk
$env:PATH="$jdk/bin;$env:PATH"
New-Item -ItemType Directory out/classes,out/dex -Force | Out-Null
javac -encoding UTF-8 --release 8 -cp $api -d out/classes src/*.java
jar cf out/app.jar -C out/classes .
java -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib $api --output out/dex out/app.jar
& "$bt/aapt2.exe" compile --dir res -o out/res.zip
& "$bt/aapt2.exe" link -I $api --manifest AndroidManifest.xml -A assets -o out/base.apk out/res.zip
jar uf out/base.apk -C out/dex classes.dex
& "$bt/zipalign.exe" -f 4 out/base.apk out/aligned.apk
if(!(Test-Path .tools/test.jks)){
 keytool -genkeypair -keystore .tools/test.jks -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname "CN=Android Debug"
}
java -jar "$bt/lib/apksigner.jar" sign --ks .tools/test.jks --ks-pass pass:android --out OpenCharade.apk out/aligned.apk
java -jar "$bt/lib/apksigner.jar" verify --verbose OpenCharade.apk
& "$bt/aapt.exe" dump badging OpenCharade.apk | Select-Object -First 12
javac -encoding UTF-8 -cp out/classes -d out Check.java
java -cp "out;out/classes" dk.tiltparty.game.Check

