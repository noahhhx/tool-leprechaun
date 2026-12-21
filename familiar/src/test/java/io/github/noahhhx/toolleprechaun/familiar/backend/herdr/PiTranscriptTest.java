package io.github.noahhhx.toolleprechaun.familiar.backend.herdr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.Gson;
import io.github.noahhhx.toolleprechaun.familiar.backend.ChatMessage;
import java.util.List;
import org.junit.jupiter.api.Test;

class PiTranscriptTest
{
	private static String message(String id, String parent, String role, String content)
	{
		return "{\"type\":\"message\",\"id\":\"" + id + "\",\"parentId\":" + (parent == null ? "null" : "\"" + parent + "\"")
			+ ",\"message\":{\"role\":\"" + role + "\",\"content\":" + content + "}}";
	}

	@Test
	void keepsOnlyUserAndAgentTextOnTheCurrentBranch()
	{
		List<String> lines = List.of(
			"{\"type\":\"session\",\"version\":3,\"id\":\"s\"}",
			"{\"type\":\"model_change\",\"id\":\"a\",\"parentId\":null}",
			message("b", "a", "system", "\"prompt\""),
			message("c", "b", "user", "[{\"type\":\"text\",\"text\":\"fix it\"}]"),
			message("d", "c", "assistant", "[{\"type\":\"thinking\",\"thinking\":\"hmm\"},{\"type\":\"toolCall\",\"name\":\"bash\"}]"),
			message("e", "d", "toolResult", "[{\"type\":\"text\",\"text\":\"ok\"}]"),
			message("f", "e", "assistant", "[{\"type\":\"text\",\"text\":\"Abandoned.\"}]"),
			message("g", "e", "assistant", "[{\"type\":\"text\",\"text\":\"Fixed.\"}]"),
			"{\"type\":\"message\",\"id\":\"h\",\"parentId\":\"g\",\"mess");
		assertEquals(List.of(
			new ChatMessage(ChatMessage.Role.USER, "fix it"),
			new ChatMessage(ChatMessage.Role.AGENT, "Fixed.")), PiTranscript.parse(lines, new Gson()));
	}
}
