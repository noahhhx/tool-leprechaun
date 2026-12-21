package io.github.noahhhx.toolleprechaun.familiar.backend.herdr;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.noahhhx.toolleprechaun.familiar.backend.ChatMessage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads a pi session file down to the text the user and the agent exchanged.
 * Entries form a tree through {@code parentId}; the current branch is the chain ending at the last entry.
 * Thinking, tool calls, and tool results are dropped.
 */
final class PiTranscript
{
	private PiTranscript()
	{
	}

	static List<ChatMessage> parse(List<String> lines, Gson gson)
	{
		Map<String, JsonObject> byId = new HashMap<>();
		JsonObject leaf = null;
		for (String line : lines)
		{
			JsonObject entry = parseLine(line, gson);
			String id = entry == null ? null : string(entry, "id");
			if (id != null && entry.has("parentId"))
			{
				byId.put(id, entry);
				leaf = entry;
			}
		}

		List<ChatMessage> messages = new ArrayList<>();
		for (JsonObject entry = leaf; entry != null; entry = byId.remove(string(entry, "parentId")))
		{
			ChatMessage message = toMessage(entry);
			if (message != null)
			{
				messages.add(message);
			}
		}
		Collections.reverse(messages);
		return messages;
	}

	private static JsonObject parseLine(String line, Gson gson)
	{
		try
		{
			return gson.fromJson(line, JsonObject.class);
		}
		catch (JsonParseException e)
		{
			// pi may be mid-write on the last line
			return null;
		}
	}

	private static ChatMessage toMessage(JsonObject entry)
	{
		JsonElement m = entry.get("message");
		if (!"message".equals(string(entry, "type")) || m == null || !m.isJsonObject())
		{
			return null;
		}
		JsonObject message = m.getAsJsonObject();
		String role = string(message, "role");
		ChatMessage.Role kind = "user".equals(role) ? ChatMessage.Role.USER
			: "assistant".equals(role) ? ChatMessage.Role.AGENT : null;
		String text = text(message.get("content"));
		return kind == null || text.isEmpty() ? null : new ChatMessage(kind, text);
	}

	private static String text(JsonElement content)
	{
		if (content == null || content.isJsonNull())
		{
			return "";
		}
		if (content.isJsonPrimitive())
		{
			return content.getAsString().trim();
		}
		StringBuilder out = new StringBuilder();
		if (content.isJsonArray())
		{
			for (JsonElement part : content.getAsJsonArray())
			{
				if (part.isJsonObject() && "text".equals(string(part.getAsJsonObject(), "type")))
				{
					String t = string(part.getAsJsonObject(), "text");
					if (t != null && !t.trim().isEmpty())
					{
						out.append(out.length() == 0 ? "" : "\n\n").append(t.trim());
					}
				}
			}
		}
		return out.toString();
	}

	private static String string(JsonObject o, String key)
	{
		JsonElement e = o.get(key);
		return e == null || !e.isJsonPrimitive() ? null : e.getAsString();
	}
}
