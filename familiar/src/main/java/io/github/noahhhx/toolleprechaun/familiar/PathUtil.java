package io.github.noahhhx.toolleprechaun.familiar;

public final class PathUtil
{
	private PathUtil()
	{
	}

	public static String expandHome(String path)
	{
		String home = System.getProperty("user.home");
		if (path.equals("~"))
		{
			return home;
		}
		if (path.startsWith("~/"))
		{
			return home + path.substring(1);
		}
		return path;
	}
}
