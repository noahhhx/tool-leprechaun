package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.nio.file.Path;
import lombok.Value;

@Value
public class SessionRequest
{
	String prompt;
	String name;
	Path cwd;
}
