package io.github.noahhhx.toolleprechaun.familiar.backend;

public class BackendException extends Exception
{
	public BackendException(String message)
	{
		super(message);
	}

	public BackendException(String message, Throwable cause)
	{
		super(message, cause);
	}
}
