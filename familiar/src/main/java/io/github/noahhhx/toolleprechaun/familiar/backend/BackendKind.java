package io.github.noahhhx.toolleprechaun.familiar.backend;

import io.github.noahhhx.toolleprechaun.familiar.backend.herdr.HerdrPiBackend;
import java.util.function.Function;

public enum BackendKind
{
	HERDR_PI("Herdr + pi", HerdrPiBackend::new);

	private final String label;
	private final Function<BackendContext, AgentBackend> factory;

	BackendKind(String label, Function<BackendContext, AgentBackend> factory)
	{
		this.label = label;
		this.factory = factory;
	}

	public AgentBackend create(BackendContext context)
	{
		return factory.apply(context);
	}

	@Override
	public String toString()
	{
		return label;
	}
}
