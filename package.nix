# Builds every plugin and installs each as a JAR that RuneLite can sideload,
# at share/runelite/sideloaded-plugins/<plugin>.jar.
{
  lib,
  stdenv,
  gradle_9,
  jdk21,
  plugins,
  version,
}:
let
  gradle = gradle_9.override { java = jdk21; };
in
stdenv.mkDerivation (finalAttrs: {
  pname = "tool-leprechaun";
  inherit version;

  src = lib.fileset.toSource {
    root = ./.;
    fileset = lib.fileset.unions (
      [
        ./settings.gradle.kts
        ./build.gradle.kts
        ./gradle/libs.versions.toml
        ./config
        ./common
      ]
      ++ map (plugin: ./${plugin}) plugins
    );
  };

  nativeBuildInputs = [ gradle ];

  # Regenerate after changing dependencies:
  # nix build .#default.mitmCache.updateScript && ./result
  mitmCache = gradle.fetchDeps {
    pkg = finalAttrs.finalPackage;
    data = ./deps.json;
  };

  gradleBuildTask = "jar";
  # Tests and RuneLite checkstyle, as ./gradlew build runs them.
  doCheck = true;
  gradleCheckTask = "check";

  installPhase = ''
    runHook preInstall
    for plugin in ${lib.escapeShellArgs plugins}; do
      install -Dm644 "$plugin/build/libs/$plugin.jar" -t $out/share/runelite/sideloaded-plugins
    done
    runHook postInstall
  '';

  meta = {
    description = "RuneLite plugins to sideload in developer mode";
    homepage = "https://github.com/noahhhx/tool-leprechaun";
    sourceProvenance = with lib.sourceTypes; [
      fromSource
      binaryBytecode # mitm cache
    ];
  };
})
