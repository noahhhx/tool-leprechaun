{
  description = "RuneLite plugins to sideload in developer mode";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-26.11";

  outputs =
    { self, nixpkgs }:
    let
      inherit (nixpkgs) lib;
      systems = [
        "x86_64-linux"
        "aarch64-linux"
      ];

      # Every subproject except common is a plugin.
      plugins = lib.attrNames (
        lib.filterAttrs (
          name: type:
          type == "directory" && name != "common" && builtins.pathExists ./${name}/build.gradle.kts
        ) (builtins.readDir ./.)
      );
    in
    {
      packages = lib.genAttrs systems (
        system:
        let
          pkgs = nixpkgs.legacyPackages.${system};
          all = pkgs.callPackage ./package.nix {
            inherit plugins;
            version = "0-unstable-${lib.substring 0 8 self.lastModifiedDate}";
          };
          # One package per plugin, so a consumer can pick which to load.
          single =
            plugin:
            pkgs.runCommand "${plugin}-${all.version}" { } ''
              install -Dm644 ${all}/share/runelite/sideloaded-plugins/${plugin}.jar -t $out/share/runelite/sideloaded-plugins
            '';
        in
        lib.genAttrs plugins single // { default = all; }
      );
    };
}
