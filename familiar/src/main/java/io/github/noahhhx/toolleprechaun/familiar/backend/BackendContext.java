package io.github.noahhhx.toolleprechaun.familiar.backend;

import com.google.gson.Gson;
import lombok.Value;

@Value
public class BackendContext
{
	String hcPath;
	String herdrAppPath;
	String herdrSpace;
	String agentCommand;
	String agentArgs;
	Gson gson;
	CommandRunner runner;
}
