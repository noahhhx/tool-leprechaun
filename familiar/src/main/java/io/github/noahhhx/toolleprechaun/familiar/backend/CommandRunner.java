package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.io.IOException;
import java.util.List;

public interface CommandRunner
{
	long DEFAULT_TIMEOUT_SECONDS = 30;

	CommandResult run(List<String> argv, long timeoutSeconds) throws IOException, InterruptedException;

	default CommandResult run(List<String> argv) throws IOException, InterruptedException
	{
		return run(argv, DEFAULT_TIMEOUT_SECONDS);
	}
}
