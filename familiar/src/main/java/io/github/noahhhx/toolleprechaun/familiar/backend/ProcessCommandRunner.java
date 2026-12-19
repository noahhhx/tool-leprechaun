package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ProcessCommandRunner implements CommandRunner
{
	@Override
	public CommandResult run(List<String> argv, long timeoutSeconds) throws IOException, InterruptedException
	{
		ProcessBuilder builder = new ProcessBuilder(argv);
		// Keep sessions from becoming children of a Herdr terminal RuneLite was launched from.
		builder.environment().remove("HC_TERMINAL_ID");
		builder.environment().remove("HC_SCOPE");
		Process process = builder.start();
		process.getOutputStream().close();
		ByteArrayOutputStream err = new ByteArrayOutputStream();
		Thread errReader = new Thread(() -> drain(process.getErrorStream(), err), "familiar-stderr");
		errReader.setDaemon(true);
		errReader.start();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Thread outReader = new Thread(() -> drain(process.getInputStream(), out), "familiar-stdout");
		outReader.setDaemon(true);
		outReader.start();
		try
		{
			if (!process.waitFor(timeoutSeconds, TimeUnit.SECONDS))
			{
				process.destroyForcibly();
				throw new IOException("Timed out: " + argv.get(0));
			}
		}
		catch (InterruptedException e)
		{
			process.destroyForcibly();
			throw e;
		}
		outReader.join(1000);
		errReader.join(1000);
		return new CommandResult(process.exitValue(),
			new String(out.toByteArray(), StandardCharsets.UTF_8),
			new String(err.toByteArray(), StandardCharsets.UTF_8));
	}

	private static void drain(InputStream in, ByteArrayOutputStream sink)
	{
		byte[] buf = new byte[8192];
		try
		{
			int n;
			while ((n = in.read(buf)) != -1)
			{
				synchronized (sink)
				{
					sink.write(buf, 0, n);
				}
			}
		}
		catch (IOException ignored)
		{
			// stream closed with the process
		}
	}
}
