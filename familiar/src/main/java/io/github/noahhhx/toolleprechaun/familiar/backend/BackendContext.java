package io.github.noahhhx.toolleprechaun.familiar.backend;

import com.google.gson.Gson;
import io.github.noahhhx.toolleprechaun.familiar.FamiliarConfig;
import lombok.Value;

@Value
public class BackendContext
{
	FamiliarConfig config;
	Gson gson;
	CommandRunner runner;
}
