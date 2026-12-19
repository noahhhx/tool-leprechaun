package io.github.noahhhx.toolleprechaun.familiar.backend;

import lombok.Value;

@Value
public class CommandResult
{
	int exitCode;
	String stdout;
	String stderr;
}
