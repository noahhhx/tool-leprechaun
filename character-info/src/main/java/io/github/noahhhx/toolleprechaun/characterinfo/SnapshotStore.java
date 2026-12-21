package io.github.noahhhx.toolleprechaun.characterinfo;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Reads and atomically writes the snapshot file. */
public class SnapshotStore
{
	private final Gson gson;
	private final Path file;

	public SnapshotStore(Gson gson, Path file)
	{
		this.gson = gson;
		this.file = file;
	}

	/** Returns null if the file is missing or unreadable. */
	public CharacterSnapshot read()
	{
		try
		{
			return gson.fromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8), CharacterSnapshot.class);
		}
		catch (IOException | JsonParseException e)
		{
			return null;
		}
	}

	public void write(CharacterSnapshot snapshot) throws IOException
	{
		Path dir = file.toAbsolutePath().getParent();
		Files.createDirectories(dir);
		Path temp = Files.createTempFile(dir, "character", ".tmp");
		try
		{
			Files.write(temp, gson.toJson(snapshot).getBytes(StandardCharsets.UTF_8));
			try
			{
				Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			}
			catch (AtomicMoveNotSupportedException e)
			{
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
			}
		}
		finally
		{
			Files.deleteIfExists(temp);
		}
	}
}
