{ pkgs, ... }:
{
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk21;
  };

  # RuneLite's GPU plugin loads libGL at runtime.
  env.LD_LIBRARY_PATH = "${pkgs.libGL}/lib";
  # Swing renders blank windows under tiling Wayland compositors without this.
  env._JAVA_AWT_WM_NONREPARENTING = "1";
}
