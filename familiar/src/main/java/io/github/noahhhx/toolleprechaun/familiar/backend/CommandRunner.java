package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.io.IOException;
import java.util.List;

public interface CommandRunner
{
	CommandResult run(List<String> argv) throws IOException, InterruptedException;
}
