package io.github.noahhhx.toolleprechaun.familiar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PathUtilTest
{
	@Test
	void expandsLeadingTildeOnly()
	{
		String home = System.getProperty("user.home");
		assertEquals(home, PathUtil.expandHome("~"));
		assertEquals(home + "/work", PathUtil.expandHome("~/work"));
		assertEquals("/a/~/b", PathUtil.expandHome("/a/~/b"));
		assertEquals("~other", PathUtil.expandHome("~other"));
	}
}
